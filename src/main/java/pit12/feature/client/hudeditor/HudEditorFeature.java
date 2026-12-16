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
package pit12.feature.client.hudeditor;

import static pit12.runtime.languages.Languages.source;

import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import org.lwjgl.input.Keyboard;
import pit12.runtime.command.CommandNode;
import pit12.runtime.command.CommandRegistry;
import pit12.runtime.config.ConfigCatalog;
import pit12.runtime.config.profile.api.Profiles;
import pit12.runtime.hud.HudRegistry;
import pit12.runtime.languages.Languages;
import pit12.shared.input.Keybind;
import pit12.shared.lifecycle.ClientLifecycle;

public final class HudEditorFeature implements ClientLifecycle {
    private final Minecraft minecraft = Minecraft.getMinecraft();
    private final HudEditorController controller;
    private final HudRegistry registry;
    private final Languages language;
    private final IntSupplier interfaceKey;
    private final Runnable webUiOpener;
    private boolean started;
    private OpenRequest pendingOpen;

    public HudEditorFeature(HudRegistry registry, CommandRegistry commands, Languages language,
            ConfigCatalog configs, Profiles profiles, IntSupplier interfaceKey,
            Runnable webUiOpener) {
        this.interfaceKey = interfaceKey;
        this.webUiOpener = webUiOpener;
        this.registry = registry;
        this.language = language;
        controller = new HudEditorController(registry, configs, profiles);
        commands.register(CommandNode.command("hudeditor", source("Open the HUD editor"))
                .executes((sender, args) -> requestOpen()).build(), true);
    }

    @Override
    public void start() {
        registry.checkThread();
        MinecraftForge.EVENT_BUS.register(this);
        started = true;
    }

    @Override
    public void stop() {
        registry.checkThread();
        if (started) {
            MinecraftForge.EVENT_BUS.unregister(this);
            started = false;
        }
        if (pendingOpen != null) {
            MinecraftForge.EVENT_BUS.unregister(pendingOpen);
            pendingOpen = null;
        }
        if (minecraft.currentScreen instanceof HudEditorScreen
                && ((HudEditorScreen) minecraft.currentScreen).belongsTo(controller)) {
            minecraft.displayGuiScreen(null);
        }
        controller.close();
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent ignoredEvent) {
        int key = interfaceKey.getAsInt();
        if (key == Keyboard.KEY_NONE || minecraft.currentScreen != null
                || !Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()
                || !Keybind.matches(key, Keyboard.getEventKey())) {
            return;
        }
        open();
    }

    private void requestOpen() {
        if (started && pendingOpen == null) {
            pendingOpen = new OpenRequest();
            MinecraftForge.EVENT_BUS.register(pendingOpen);
        }
    }

    public final class OpenRequest {
        @SubscribeEvent
        public void onClientTick(ClientTickEvent event) {
            // GuiChat closes itself after dispatching a command.
            if (event.phase != Phase.END || minecraft.currentScreen instanceof GuiChat) {
                return;
            }
            MinecraftForge.EVENT_BUS.unregister(this);
            pendingOpen = null;
            open();
        }
    }

    private void open() {
        registry.checkThread();
        if (!started) {
            return;
        }
        if (minecraft.currentScreen instanceof HudEditorScreen
                && ((HudEditorScreen) minecraft.currentScreen).belongsTo(controller)) {
            return;
        }
        minecraft.displayGuiScreen(new HudEditorScreen(controller, minecraft.currentScreen,
                language, interfaceKey, webUiOpener));
    }
}
