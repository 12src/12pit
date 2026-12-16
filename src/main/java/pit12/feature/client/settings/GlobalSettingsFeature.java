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
package pit12.feature.client.settings;

import static pit12.runtime.languages.Languages.source;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pit12.feature.client.settings.api.GlobalConfig;
import pit12.feature.client.settings.api.GlobalPreferences;
import pit12.runtime.config.ConfigCatalog;
import pit12.runtime.config.ConfigChangeListener;
import pit12.runtime.config.ConfigChangeSet;
import pit12.runtime.config.ConfigSnapshot;
import pit12.runtime.config.Setting;
import pit12.runtime.languages.Languages;
import pit12.shared.event.Listeners;
import pit12.shared.lifecycle.ClientLifecycle;
import pit12.shared.storage.AtomicFile;

public final class GlobalSettingsFeature
        implements ClientLifecycle, GlobalPreferences, ConfigChangeListener {
    private static final Logger LOGGER = LogManager.getLogger(GlobalSettingsFeature.class);
    private final ConfigCatalog catalog;
    private final GlobalConfig config;
    private final Languages language;
    private final Path path;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Set<String> favorites = new LinkedHashSet<>();
    private final Set<String> editedWhileLoading = new LinkedHashSet<>();
    private ScheduledExecutorService worker;
    private ScheduledFuture<?> pendingWrite;
    private final Listeners<Runnable> listeners = new Listeners<>();
    private boolean ready;
    private boolean applying;
    private String problem;
    private long generation;

    public GlobalSettingsFeature(ConfigCatalog catalog, GlobalConfig config, Languages language,
            Path path) {
        this.catalog = catalog;
        this.config = config;
        this.language = language;
        this.path = path;
    }

    @Override
    public void start() {
        if (worker != null)
            return;
        language.select(config.language().get());
        ready = false;
        problem = null;
        editedWhileLoading.clear();
        long activeGeneration = ++generation;
        worker = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "12pit-global-settings");
            thread.setDaemon(true);
            return thread;
        });
        catalog.addListener(this);
        worker.execute(() -> {
            boolean missing;
            JsonObject loaded;
            try {
                missing = Files.notExists(path);
                if (missing) {
                    loaded = new JsonObject();
                    loaded.addProperty("schemaVersion", 1);
                } else {
                    loaded = read(path);
                }
            } catch (IOException | JsonParseException | IllegalArgumentException
                    | SecurityException failure) {
                dispatch(activeGeneration, () -> failed(failure));
                return;
            }
            dispatch(activeGeneration, () -> {
                try {
                    applyLoaded(loaded);
                } catch (IllegalArgumentException failure) {
                    failed(failure);
                    return;
                }
                ready = true;
                if (missing || !editedWhileLoading.isEmpty())
                    save();
                editedWhileLoading.clear();
                listeners.notify(Runnable::run);
            });
        });
    }

    @Override
    public void stop() {
        catalog.removeListener(this);
        if (worker == null)
            return;
        if (pendingWrite != null)
            pendingWrite.cancel(false);
        if (ready) {
            String text = encode();
            long activeGeneration = generation;
            worker.execute(() -> write(text, activeGeneration));
        }
        generation++;
        worker.shutdown();
        try {
            if (!worker.awaitTermination(2000L, TimeUnit.MILLISECONDS)) {
                worker.shutdownNow();
                if (!worker.awaitTermination(2000L, TimeUnit.MILLISECONDS))
                    throw new IllegalStateException("Global settings worker did not stop");
            }
        } catch (InterruptedException failure) {
            worker.shutdownNow();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while saving global settings", failure);
        }
        worker = null;
        pendingWrite = null;
        ready = false;
    }

    @Override
    public GlobalConfig config() {
        return config;
    }

    @Override
    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Runnable listener) {
        listeners.remove(listener);
    }

    @Override
    public boolean ready() {
        return ready;
    }

    @Override
    public String problem() {
        return problem;
    }

    @Override
    public List<String> favorites() {
        return new ArrayList<>(favorites);
    }

    @Override
    public void setFavorite(String featureId, boolean favorite) {
        if (favorite ? favorites.add(featureId) : favorites.remove(featureId)) {
            save();
            listeners.notify(Runnable::run);
        }
    }

    @Override
    public void onConfigChanged(ConfigChangeSet changes) {
        if (changes.affects(config.id(), config.language().id()))
            language.select(config.language().get());
        if (applying)
            return;
        if (!ready) {
            for (Setting<?> setting : config.settings()) {
                if (changes.affects(config.id(), setting.id()))
                    editedWhileLoading.add(setting.id());
            }
            return;
        }
        save();
    }

    private void applyLoaded(JsonObject root) {
        JsonElement version = root.get("schemaVersion");
        if (version == null || !version.isJsonPrimitive()
                || !version.getAsJsonPrimitive().isNumber() || !"1".equals(version.getAsString()))
            throw new IllegalArgumentException("Unsupported global settings version");
        Set<String> loadedFavorites = new LinkedHashSet<>();
        JsonElement entries = root.get("favorites");
        if (entries != null) {
            if (!entries.isJsonArray())
                throw new IllegalArgumentException("Expected a favorite feature list");
            for (JsonElement entry : entries.getAsJsonArray()) {
                if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()
                        || entry.getAsString().isEmpty())
                    throw new IllegalArgumentException("Invalid favorite feature ID");
                loadedFavorites.add(entry.getAsString());
            }
        }
        JsonElement settings = root.get("settings");
        if (settings != null && !settings.isJsonObject())
            throw new IllegalArgumentException("Expected global settings");
        Map<String, Object> values = new LinkedHashMap<>();
        for (Setting<?> setting : config.settings()) {
            if (editedWhileLoading.contains(setting.id())) {
                values.put(setting.id(), setting.get());
                continue;
            }
            JsonElement value =
                    settings == null ? null : settings.getAsJsonObject().get(setting.id());
            if (value == null)
                continue;
            if (setting == config.language()) {
                String locale = "en-us";
                if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    locale = value.getAsString().toLowerCase(Locale.ROOT);
                    try {
                        language.name(locale);
                    } catch (IllegalArgumentException failure) {
                        locale = "en-us";
                    }
                }
                values.put(setting.id(), locale);
                continue;
            }
            if (!value.isJsonPrimitive())
                throw new IllegalArgumentException("Invalid global setting: " + setting.id());
            JsonPrimitive primitive = value.getAsJsonPrimitive();
            if (setting.storageType() == Setting.StorageType.STRING && primitive.isString())
                values.put(setting.id(), primitive.getAsString());
            else if (setting.storageType() == Setting.StorageType.BOOLEAN && primitive.isBoolean())
                values.put(setting.id(), primitive.getAsBoolean());
            else if (setting.storageType() == Setting.StorageType.INTEGER && primitive.isNumber())
                values.put(setting.id(), Integer.parseInt(primitive.getAsString()));
            else
                throw new IllegalArgumentException("Invalid global setting: " + setting.id());
        }
        applying = true;
        try {
            catalog.apply(new ConfigSnapshot(Collections.singletonMap(config.id(), values)));
        } finally {
            applying = false;
        }
        favorites.clear();
        favorites.addAll(loadedFavorites);
    }

    private static JsonObject read(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement root = new JsonParser().parse(reader);
            if (!root.isJsonObject())
                throw new IllegalArgumentException("Expected a JSON object");
            return root.getAsJsonObject();
        }
    }

    private String encode() {
        JsonObject document = new JsonObject();
        document.addProperty("schemaVersion", 1);
        JsonObject settings = new JsonObject();
        for (Setting<?> setting : config.settings()) {
            Object value = setting.get();
            if (value instanceof Boolean)
                settings.addProperty(setting.id(), (Boolean) value);
            else if (value instanceof String)
                settings.addProperty(setting.id(), (String) value);
            else
                settings.addProperty(setting.id(), (Number) value);
        }
        document.add("settings", settings);
        JsonArray entries = new JsonArray();
        for (String favorite : favorites)
            entries.add(new JsonPrimitive(favorite));
        document.add("favorites", entries);
        return gson.toJson(document);
    }

    private void save() {
        if (pendingWrite != null)
            pendingWrite.cancel(false);
        String text = encode();
        long activeGeneration = generation;
        pendingWrite =
                worker.schedule(() -> write(text, activeGeneration), 250L, TimeUnit.MILLISECONDS);
    }

    private void write(String text, long activeGeneration) {
        try {
            AtomicFile.write(path, text);
            dispatch(activeGeneration, () -> {
                if (problem != null) {
                    problem = null;
                    listeners.notify(Runnable::run);
                }
            });
        } catch (IOException | SecurityException failure) {
            LOGGER.warn("Could not save global settings to {}", path, failure);
            dispatch(activeGeneration, () -> {
                problem = source("Could not save configuration interface settings");
                listeners.notify(Runnable::run);
            });
        }
    }

    private void failed(Exception failure) {
        problem = source("Could not load configuration interface settings");
        LOGGER.warn("Could not load global settings from {}", path, failure);
        listeners.notify(Runnable::run);
    }

    private void dispatch(long activeGeneration, Runnable task) {
        catalog.clientThread().execute(() -> {
            if (worker != null && generation == activeGeneration)
                task.run();
        });
    }
}
