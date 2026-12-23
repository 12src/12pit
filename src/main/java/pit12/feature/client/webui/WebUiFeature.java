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
package pit12.feature.client.webui;

import static pit12.runtime.languages.Languages.source;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pit12.feature.client.relation.api.Relations;
import pit12.feature.client.settings.api.GlobalPreferences;
import pit12.feature.client.webui.api.WebUi;
import pit12.feature.combat.swap.api.SwapBindings;
import pit12.runtime.command.CommandNode;
import pit12.runtime.command.CommandRegistry;
import pit12.runtime.config.ConfigCatalog;
import pit12.runtime.config.profile.api.Profiles;
import pit12.runtime.languages.Languages;
import pit12.shared.lifecycle.ClientLifecycle;

public final class WebUiFeature implements ClientLifecycle, WebUi {
    private static final Logger LOGGER = LogManager.getLogger(WebUiFeature.class);
    private final WebUiServer server;
    private final WebUiApi api;
    private boolean started;

    public WebUiFeature(ConfigCatalog profileConfigs, ConfigCatalog globalConfigs,
            Profiles profiles, Relations relations, SwapBindings swapBindings,
            GlobalPreferences preferences, CommandRegistry commands, Languages language) {
        WebUiEvents events = new WebUiEvents();
        api = new WebUiApi(profileConfigs, globalConfigs, profiles, relations, swapBindings,
                language, preferences, events);
        WebUiRoutes routes = new WebUiRoutes();
        api.register(routes);
        server = new WebUiServer(Minecraft.getMinecraft(), routes, events);
        commands.register(
                CommandNode.command("settings", source("Open the configuration interface"))
                        .aliases("config", "clickgui").executes((sender, args) -> open()).build(),
                true);
    }

    @Override
    public void start() {
        if (started) {
            return;
        }
        try {
            server.start();
        } catch (IOException failure) {
            LOGGER.warn("Configuration interface is unavailable", failure);
            return;
        }
        api.start();
        started = true;
        LOGGER.info("Configuration interface available at {}", server.address());
    }

    @Override
    public void stop() {
        started = false;
        server.stop();
        api.stop();
    }

    @Override
    public boolean available() {
        return started;
    }

    @Override
    public void open() {
        if (!started) {
            return;
        }
        URI address = server.address();
        Thread opener = new Thread(() -> {
            try {
                if (!Desktop.isDesktopSupported()
                        || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    throw new IOException("Desktop browser is unavailable");
                }
                Desktop.getDesktop().browse(address);
            } catch (IOException | RuntimeException failure) {
                LOGGER.warn("Could not open settings page at {}", address, failure);
            }
        }, "12pit-web-open");
        opener.setDaemon(true);
        opener.start();
    }
}
