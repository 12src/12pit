/*
 * This file is part of 12pit.
 *
 * Copyright (C) 2026 The 12pit Authors and contributors <https://github.com/12src/12pit>
 *
 * 12pit is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * 12pit is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with 12pit. If not, see <https://www.gnu.org/licenses/>.
 */
package pit12.runtime.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pit12.runtime.languages.Languages;
import pit12.shared.concurrent.ClientThread;

public final class ConfigCatalog {
    private static final Logger LOGGER = LogManager.getLogger(ConfigCatalog.class);
    private final List<FeatureConfig> features = new ArrayList<>();
    private final Map<String, FeatureConfig> featuresById = new LinkedHashMap<>();
    private final Map<Setting<?>, FeatureConfig> settingOwners = new IdentityHashMap<>();
    private final List<ConfigChangeListener> listeners = new ArrayList<>();
    private boolean registrationFinished;
    private long revision;
    private List<ConfigChangeSet.Change> pendingChanges;
    private final ClientThread client;

    public ConfigCatalog(ClientThread client) {
        this.client = client;
    }

    public ClientThread clientThread() {
        return client;
    }

    public void register(FeatureConfig feature) {
        client.check();
        if (registrationFinished) {
            throw new IllegalStateException("Config registration is closed");
        }
        if (featuresById.containsKey(feature.id())) {
            throw new IllegalArgumentException("Duplicate feature id: " + feature.id());
        }
        feature.completeHudGroups();
        for (Setting<?> setting : feature.settings()) {
            setting.bind(this::onSettingChanged, client::check);
            settingOwners.put(setting, feature);
        }
        features.add(feature);
        featuresById.put(feature.id(), feature);
    }

    public void localize(Languages language) {
        client.check();
        for (FeatureCategory category : FeatureCategory.values()) {
            category.localize(language);
        }
        for (FeatureConfig feature : features) {
            feature.localize(language);
        }
    }

    public void finishRegistration() {
        client.check();
        registrationFinished = true;
    }

    public List<FeatureConfig> features() {
        client.check();
        return Collections.unmodifiableList(features);
    }

    public FeatureConfig feature(String featureId) {
        client.check();
        return featuresById.get(featureId);
    }

    public void addListener(ConfigChangeListener listener) {
        client.check();
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(ConfigChangeListener listener) {
        client.check();
        listeners.remove(listener);
    }

    /** Once features are running, stick to the client thread for catalog values. */
    public ConfigSnapshot snapshot() {
        client.check();
        LinkedHashMap<String, Map<String, Object>> values = new LinkedHashMap<>();
        for (FeatureConfig feature : features) {
            LinkedHashMap<String, Object> featureValues = new LinkedHashMap<>();
            for (Setting<?> setting : feature.settings()) {
                featureValues.put(setting.id(), setting.get());
            }
            values.put(feature.id(), featureValues);
        }
        return new ConfigSnapshot(values);
    }

    public ConfigSnapshot defaults() {
        client.check();
        LinkedHashMap<String, Map<String, Object>> values = new LinkedHashMap<>();
        for (FeatureConfig feature : features) {
            LinkedHashMap<String, Object> featureValues = new LinkedHashMap<>();
            for (Setting<?> setting : feature.settings()) {
                featureValues.put(setting.id(), setting.defaultValue());
            }
            values.put(feature.id(), featureValues);
        }
        return new ConfigSnapshot(values);
    }

    public ConfigSnapshot normalize(ConfigSnapshot snapshot) {
        client.check();
        return normalize(snapshot, null);
    }

    public ConfigSnapshot recoverSavedValues(ConfigSnapshot snapshot, Consumer<String> problems) {
        client.check();
        return normalize(snapshot, problems);
    }

    private ConfigSnapshot normalize(ConfigSnapshot snapshot, Consumer<String> problems) {
        LinkedHashMap<String, Map<String, Object>> values = new LinkedHashMap<>();
        for (FeatureConfig feature : features) {
            Map<String, Object> suppliedValues = snapshot.feature(feature.id());
            LinkedHashMap<String, Object> featureValues = new LinkedHashMap<>();
            for (Setting<?> setting : feature.settings()) {
                Object candidate =
                        suppliedValues != null && suppliedValues.containsKey(setting.id())
                                ? suppliedValues.get(setting.id())
                                : setting.defaultValue();
                try {
                    featureValues.put(setting.id(), setting.requireValue(candidate));
                } catch (IllegalArgumentException failure) {
                    if (problems == null) {
                        throw failure;
                    }
                    problems.accept(
                            feature.id() + "." + setting.id() + ": " + failure.getMessage());
                    featureValues.put(setting.id(), setting.defaultValue());
                }
            }
            values.put(feature.id(), featureValues);
        }
        return new ConfigSnapshot(values);
    }

    /** Direct edits take effect immediately. Notify listeners once, even if a later edit fails. */
    public void batchChanges(Runnable edits) {
        client.check();
        if (pendingChanges != null) {
            edits.run();
            return;
        }
        List<ConfigChangeSet.Change> changes = new ArrayList<>();
        pendingChanges = changes;
        try {
            edits.run();
        } finally {
            pendingChanges = null;
            if (!changes.isEmpty()) {
                notifyListeners(changes);
            }
        }
    }

    /** A bad value cancels the whole update. Missing values go back to defaults. */
    public void apply(ConfigSnapshot snapshot) {
        client.check();
        ConfigSnapshot normalized = normalize(snapshot);
        LinkedHashMap<Setting<?>, Object> candidates = new LinkedHashMap<>();
        for (FeatureConfig feature : features) {
            Map<String, Object> featureValues = normalized.feature(feature.id());
            for (Setting<?> setting : feature.settings()) {
                candidates.put(setting, featureValues.get(setting.id()));
            }
        }
        ArrayList<ConfigChangeSet.Change> changes = new ArrayList<>();
        for (Map.Entry<Setting<?>, Object> candidateEntry : candidates.entrySet()) {
            Setting<?> setting = candidateEntry.getKey();
            Object candidate = candidateEntry.getValue();
            if (Objects.equals(setting.get(), candidate)) {
                continue;
            }
            changes.add(new ConfigChangeSet.Change(settingOwners.get(setting).id(), setting.id()));
        }
        if (changes.isEmpty()) {
            return;
        }
        for (Map.Entry<Setting<?>, Object> candidateEntry : candidates.entrySet()) {
            candidateEntry.getKey().applyValidated(candidateEntry.getValue());
        }
        notifyListeners(changes);
    }

    private void onSettingChanged(Setting<?> setting) {
        ConfigChangeSet.Change change =
                new ConfigChangeSet.Change(settingOwners.get(setting).id(), setting.id());
        if (pendingChanges != null) {
            pendingChanges.add(change);
        } else {
            notifyListeners(Collections.singletonList(change));
        }
    }

    private void notifyListeners(List<ConfigChangeSet.Change> changes) {
        if (pendingChanges != null) {
            pendingChanges.addAll(changes);
            return;
        }
        ConfigChangeSet changeSet = new ConfigChangeSet(++revision, changes);
        ConfigChangeListener[] listenerSnapshot = listeners.toArray(new ConfigChangeListener[0]);
        for (ConfigChangeListener listener : listenerSnapshot) {
            try {
                listener.onConfigChanged(changeSet);
            } catch (RuntimeException failure) {
                LOGGER.error("Config listener {} failed after revision {}",
                        listener.getClass().getName(), changeSet.revision(), failure);
            }
        }
    }
}
