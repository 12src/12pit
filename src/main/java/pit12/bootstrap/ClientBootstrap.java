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
package pit12.bootstrap;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pit12.feature.client.denick.DenickConfig;
import pit12.feature.client.denick.DenickFeature;
import pit12.feature.client.denick.DenickNamesBinding;
import pit12.feature.client.denick.api.DenickAutomation;
import pit12.feature.client.denick.api.DenickNames;
import pit12.feature.client.discordrpc.DiscordRpcFeature;
import pit12.feature.client.hudeditor.HudEditorFeature;
import pit12.feature.client.latency.LatencyProbeFeature;
import pit12.feature.client.relation.RelationFeature;
import pit12.feature.client.relation.api.RelationLookup;
import pit12.feature.client.relation.api.Relations;
import pit12.feature.client.settings.GlobalSettingsFeature;
import pit12.feature.client.settings.api.GlobalConfig;
import pit12.feature.client.settings.api.GlobalPreferences;
import pit12.feature.client.webui.WebUiFeature;
import pit12.feature.client.webui.api.WebUi;
import pit12.feature.combat.autoclicker.AutoClickerConfig;
import pit12.feature.combat.autoclicker.AutoClickerFeature;
import pit12.feature.combat.autouse.AutoUseConfig;
import pit12.feature.combat.autouse.AutoUseFeature;
import pit12.feature.combat.enhancedmlb.EnhancedMlbBinding;
import pit12.feature.combat.enhancedmlb.EnhancedMlbConfig;
import pit12.feature.combat.enhancedmlb.EnhancedMlbFeature;
import pit12.feature.combat.enhancedtelebow.EnhancedTelebowBinding;
import pit12.feature.combat.enhancedtelebow.EnhancedTelebowConfig;
import pit12.feature.combat.enhancedtelebow.EnhancedTelebowFeature;
import pit12.feature.combat.nojumpdelay.NoJumpDelayBinding;
import pit12.feature.combat.nojumpdelay.NoJumpDelayConfig;
import pit12.feature.combat.nojumpdelay.NoJumpDelayFeature;
import pit12.feature.combat.smartblock.SmartBlockBinding;
import pit12.feature.combat.smartblock.SmartBlockConfig;
import pit12.feature.combat.smartblock.SmartBlockFeature;
import pit12.feature.combat.sprint.AutoSprintBinding;
import pit12.feature.combat.sprint.AutoSprintConfig;
import pit12.feature.combat.sprint.AutoSprintFeature;
import pit12.feature.combat.swap.SwapConfig;
import pit12.feature.combat.swap.SwapFeature;
import pit12.feature.combat.swap.SwapHooksBinding;
import pit12.feature.combat.swap.api.SwapBindings;
import pit12.feature.misc.autodenick.AutoDenickConfig;
import pit12.feature.misc.autodenick.AutoDenickFeature;
import pit12.feature.misc.autofish.AutoFishConfig;
import pit12.feature.misc.autofish.AutoFishFeature;
import pit12.feature.misc.banalert.BanAlertConfig;
import pit12.feature.misc.banalert.BanAlertFeature;
import pit12.feature.misc.chatmacro.ChatMacroConfig;
import pit12.feature.misc.chatmacro.ChatMacroFeature;
import pit12.feature.misc.quickmath.AutoQuickMathConfig;
import pit12.feature.misc.quickmath.AutoQuickMathFeature;
import pit12.feature.patch.commandfix.CommandFixBinding;
import pit12.feature.patch.commandfix.CommandFixConfig;
import pit12.feature.patch.commandfix.CommandFixFeature;
import pit12.feature.patch.fontcachefix.FontCacheFixBinding;
import pit12.feature.patch.fontcachefix.FontCacheFixConfig;
import pit12.feature.patch.fontcachefix.FontCacheFixFeature;
import pit12.feature.patch.resourceleakfix.ResourceLeakFixBinding;
import pit12.feature.patch.resourceleakfix.ResourceLeakFixConfig;
import pit12.feature.patch.resourceleakfix.ResourceLeakFixFeature;
import pit12.feature.patch.scoreboardfix.ScoreboardFixBinding;
import pit12.feature.patch.scoreboardfix.ScoreboardFixConfig;
import pit12.feature.patch.scoreboardfix.ScoreboardFixFeature;
import pit12.feature.provider.telebow.TelebowPredictionConfig;
import pit12.feature.provider.telebow.TelebowPredictionFeature;
import pit12.feature.provider.telebow.api.TelebowPrediction;
import pit12.feature.provider.timertracking.TimerTrackingConfig;
import pit12.feature.provider.timertracking.TimerTrackingFeature;
import pit12.feature.provider.timertracking.api.TimerTracking;
import pit12.feature.render.chams.ChamsConfig;
import pit12.feature.render.chams.ChamsFeature;
import pit12.feature.render.eventlist.EventListConfig;
import pit12.feature.render.eventlist.EventListFeature;
import pit12.feature.render.focus.FocusConfig;
import pit12.feature.render.focus.FocusFeature;
import pit12.feature.render.freecam.FreeCameraBinding;
import pit12.feature.render.freecam.FreeCameraConfig;
import pit12.feature.render.freecam.FreeCameraFeature;
import pit12.feature.render.gamma.GammaBinding;
import pit12.feature.render.gamma.GammaConfig;
import pit12.feature.render.gamma.GammaFeature;
import pit12.feature.render.itemesp.ItemEspConfig;
import pit12.feature.render.itemesp.ItemEspFeature;
import pit12.feature.render.nametag.NametagConfig;
import pit12.feature.render.nametag.NametagFeature;
import pit12.feature.render.nametag.NametagNamesBinding;
import pit12.feature.render.playeresp.PlayerEspConfig;
import pit12.feature.render.playeresp.PlayerEspFeature;
import pit12.feature.render.playerlist.PlayerListConfig;
import pit12.feature.render.playerlist.PlayerListFeature;
import pit12.feature.render.ringhelper.RingHelperConfig;
import pit12.feature.render.ringhelper.RingHelperFeature;
import pit12.feature.render.telebowlanding.TelebowLandingConfig;
import pit12.feature.render.telebowlanding.TelebowLandingFeature;
import pit12.feature.render.timers.TimersConfig;
import pit12.feature.render.timers.TimersFeature;
import pit12.feature.render.tooltip.TooltipConfig;
import pit12.feature.render.tooltip.TooltipFeature;
import pit12.platform.discord.DiscordIpcConnection;
import pit12.platform.forge.ForgeCommandAdapter;
import pit12.platform.lunar.LunarInput;
import pit12.platform.lunar.LunarSupport;
import pit12.platform.mixinconfig.MixinFailureWarning;
import pit12.platform.oneconfig.OneConfigSupport;
import pit12.runtime.arrow.ArrowTracker;
import pit12.runtime.command.CommandRegistry;
import pit12.runtime.config.ConfigCatalog;
import pit12.runtime.config.profile.ProfileService;
import pit12.runtime.config.profile.api.Profiles;
import pit12.runtime.hud.HudRegistry;
import pit12.runtime.input.InputBlockBinding;
import pit12.runtime.input.InputBlocker;
import pit12.runtime.input.InputTickBinding;
import pit12.runtime.input.InputTicks;
import pit12.runtime.item.InventoryClicks;
import pit12.runtime.languages.Languages;
import pit12.runtime.nick.NickTracker;
import pit12.runtime.pit.PitContext;
import pit12.runtime.pit.PitContextTracker;
import pit12.runtime.player.PlayerEntityTracker;
import pit12.runtime.player.PlayerEquipmentAccess;
import pit12.runtime.player.PlayerEquipmentTracker;
import pit12.runtime.player.PlayerNameCache;
import pit12.runtime.player.TabPresence;
import pit12.runtime.player.TabPresenceTracker;
import pit12.runtime.scoreboard.SidebarCache;
import pit12.runtime.session.ClientSession;
import pit12.runtime.session.ClientSessionBinding;
import pit12.shared.concurrent.ClientThread;
import pit12.shared.event.Listeners;
import pit12.shared.input.MinecraftActions;
import pit12.shared.lifecycle.ClientLifecycle;
import pit12.shared.lifecycle.ClientShutdownBinding;
import pit12.shared.rendering.OpenGlTextureState;
import pit12.shared.rendering.PlayerOpacity;
import pit12.shared.rendering.TextureState;

public final class ClientBootstrap {
    private static final Logger LOGGER = LogManager.getLogger(ClientBootstrap.class);
    private final List<ClientLifecycle> components = new ArrayList<>();
    private final List<ClientLifecycle> startedComponents = new ArrayList<>();
    private final ClientThread client;
    private final Languages language;
    private final ClientShutdownBinding shutdown;
    private boolean started;

    public ClientBootstrap() {
        // BootstrapLayoutTest reads the section and category comments.
        // Shared runtime
        Minecraft minecraft = Minecraft.getMinecraft();
        client = new ClientThread(minecraft::isCallingFromMinecraftThread,
                minecraft::addScheduledTask);
        language = new Languages(client);
        ConfigCatalog profileConfigs = new ConfigCatalog(client);
        ConfigCatalog globalConfigs = new ConfigCatalog(client);
        shutdown = (ClientShutdownBinding) minecraft;
        ClientSession session =
                new ClientSession(minecraft, client, (ClientSessionBinding) minecraft);
        components.add(session);
        ArrowTracker arrows = new ArrowTracker(minecraft, session);
        components.add(arrows);
        InputBlocker input = new InputBlocker(minecraft, client, (InputBlockBinding) minecraft,
                LunarSupport.isLoaded() ? () -> LunarInput.preservedSprintKey(minecraft)
                        : () -> null);
        components.add(input);
        InputTicks inputTicks = new InputTicks(client, (InputTickBinding) minecraft);
        components.add(inputTicks);
        InventoryClicks inventoryClicks = new InventoryClicks((InventoryClicks.Binding) minecraft);
        components.add(inventoryClicks);
        CommandRegistry commands = new CommandRegistry(client, profileConfigs,
                ForgeCommandAdapter::register, language);
        components.add(commands);
        PitContextTracker pitContext = new PitContextTracker(session);
        components.add(pitContext);
        PlayerEntityTracker players = new PlayerEntityTracker(session);
        components.add(players);
        PlayerEquipmentTracker playerEquipment = new PlayerEquipmentTracker(session, players);
        components.add(playerEquipment);
        TabPresenceTracker presence = new TabPresenceTracker(session);
        components.add(presence);
        PlayerNameCache playerNames = new PlayerNameCache(minecraft, session, presence);
        components.add(playerNames);
        NickTracker nicks = new NickTracker(client, presence, playerNames);
        components.add(nicks);
        SidebarCache sidebar = new SidebarCache(minecraft, session);
        components.add(sidebar);
        HudRegistry hudRegistry = new HudRegistry(client);
        Supplier<TextureState> textureStates = OpenGlTextureState::new;
        ProfileService profiles = new ProfileService(profileConfigs,
                new File(minecraft.mcDataDir, "12pit/config").toPath());
        components.add(profiles);
        // Feature dependencies
        // Category: Client
        GlobalPreferences preferences = registerGlobalSettings(globalConfigs,
                new File(minecraft.mcDataDir, "12pit/webui.json").toPath());
        Listeners<IntConsumer> latencySamples =
                registerLatencyProbe(globalConfigs, preferences.config(), session, profileConfigs);
        Relations relations = registerRelations(presence,
                new File(minecraft.mcDataDir, "12pit/relations.json").toPath(), client, commands);
        // Category: Combat
        SwapBindings swapBindings = registerSwap(minecraft, client, profileConfigs, session,
                commands, new File(minecraft.mcDataDir, "12pit/swap-bindings.json").toPath(),
                (SwapHooksBinding) minecraft, input, inputTicks, inventoryClicks);
        // Category: Client
        WebUi webUi = registerWebUi(profileConfigs, globalConfigs, profiles, relations,
                swapBindings, preferences, commands);
        // Category: Provider
        DenickFeature denick = registerDenick(minecraft, profileConfigs, session, pitContext,
                presence, playerNames, nicks, players, playerEquipment, commands,
                new File(minecraft.mcDataDir, "12pit/denick-cache.json").toPath());
        TelebowPrediction prediction = registerTelebowPrediction(minecraft, session, profileConfigs,
                relations, arrows, players, pitContext, latencySamples);
        TimerTracking timers = registerTimerTracking(minecraft, session, profileConfigs, relations,
                arrows, players, playerEquipment, pitContext, latencySamples);
        // Features
        // Category: Client
        registerDiscordRpc(globalConfigs, preferences.config());
        registerHudEditor(hudRegistry, commands, profileConfigs, profiles, preferences.config(),
                webUi);
        // Category: Combat
        registerAutoClicker(minecraft, profileConfigs, input);
        registerAutoSprint(profileConfigs, (AutoSprintBinding) minecraft);
        registerAutoUse(minecraft, profileConfigs, session, input, inputTicks,
                (MinecraftActions) minecraft);
        registerEnhancedMlb(profileConfigs, (EnhancedMlbBinding) minecraft);
        registerEnhancedTelebow(minecraft, profileConfigs, (EnhancedTelebowBinding) minecraft,
                arrows, prediction);
        registerNoJumpDelay(profileConfigs, (NoJumpDelayBinding) minecraft);
        registerSmartBlock(minecraft, profileConfigs, session, (SmartBlockBinding) minecraft,
                inputTicks);
        // Category: Render
        registerChams(minecraft, profileConfigs);
        registerEventList(profileConfigs, hudRegistry, commands);
        registerFocus(minecraft, profileConfigs, input, relations, playerNames);
        registerFreeCamera(minecraft, profileConfigs, input, (FreeCameraBinding) minecraft);
        registerGamma(profileConfigs, (GammaBinding) minecraft.entityRenderer);
        registerItemEsp(profileConfigs, session, sidebar, textureStates.get());
        registerNametag(minecraft, profileConfigs, session, playerEquipment, denick, nicks, timers,
                prediction, textureStates.get());
        registerPlayerEsp(profileConfigs, session, presence, relations, players, playerEquipment,
                textureStates.get());
        registerPlayerList(profileConfigs, playerNames, players, playerEquipment, pitContext,
                hudRegistry, relations, presence, denick, nicks);
        registerRingHelper(minecraft, profileConfigs, session, pitContext, textureStates.get());
        registerTelebowLanding(minecraft, profileConfigs, session, arrows, relations,
                textureStates.get(), prediction);
        registerTimers(minecraft, profileConfigs, session, playerNames, hudRegistry, timers,
                prediction);
        registerTooltip(profileConfigs);
        // Category: Misc
        registerAutoDenick(profileConfigs, denick);
        registerAutoFish(profileConfigs, session, (MinecraftActions) minecraft);
        registerAutoQuickMath(profileConfigs);
        registerBanAlert(minecraft, profileConfigs, session, presence);
        registerChatMacro(minecraft, profileConfigs, session, sidebar, input, commands,
                new File(minecraft.mcDataDir, "12pit/chat-macros.json").toPath());
        // Category: Patch
        registerCommandFix(profileConfigs, (CommandFixBinding) ClientCommandHandler.instance);
        if (minecraft instanceof FontCacheFixBinding) {
            registerFontCacheFix(profileConfigs, (FontCacheFixBinding) minecraft);
        }
        if (FMLClientHandler.instance().hasOptifine()) {
            registerResourceLeakFix(profileConfigs,
                    (ResourceLeakFixBinding) minecraft.getTextureMapBlocks());
        }
        registerScoreboardFix(profileConfigs, (ScoreboardFixBinding) minecraft);
        // Platform integrations
        components.add(new MixinFailureWarning(minecraft, session, language));
        OneConfigSupport oneConfig = new OneConfigSupport(profileConfigs, hudRegistry);
        components.add(oneConfig);
        language.addListener(() -> profileConfigs.localize(language));
        language.addListener(() -> globalConfigs.localize(language));
        globalConfigs.finishRegistration();
        profileConfigs.finishRegistration();
    }

    // Feature dependencies
    // Category: Client
    private GlobalPreferences registerGlobalSettings(ConfigCatalog globalConfigs, Path path) {
        GlobalConfig config = new GlobalConfig();
        globalConfigs.register(config);
        GlobalSettingsFeature preferences =
                new GlobalSettingsFeature(globalConfigs, config, language, path);
        components.add(preferences);
        return preferences;
    }

    private Listeners<IntConsumer> registerLatencyProbe(ConfigCatalog globalConfigs,
            GlobalConfig config, ClientSession session, ConfigCatalog profileConfigs) {
        Listeners<IntConsumer> samples = new Listeners<>();
        IntConsumer publish = millis -> profileConfigs
                .batchChanges(() -> samples.notify(listener -> listener.accept(millis)));
        components.add(new LatencyProbeFeature(globalConfigs, config, session, publish));
        return samples;
    }

    private Relations registerRelations(TabPresence presence, Path path, ClientThread client,
            CommandRegistry commands) {
        RelationFeature relations = new RelationFeature(presence, path, client, commands, language);
        components.add(relations);
        return relations;
    }

    // Category: Combat
    private SwapBindings registerSwap(Minecraft minecraft, ClientThread client,
            ConfigCatalog profileConfigs, ClientSession session, CommandRegistry commands,
            Path path, SwapHooksBinding binding, InputBlocker input, InputTicks inputTicks,
            InventoryClicks inventoryClicks) {
        SwapConfig config = new SwapConfig();
        profileConfigs.register(config);
        SwapFeature swap = new SwapFeature(minecraft, client, profileConfigs, config, session,
                commands, path, binding, input, inputTicks, inventoryClicks, language);
        components.add(swap);
        return swap.bindings();
    }

    // Category: Client
    private WebUi registerWebUi(ConfigCatalog profileConfigs, ConfigCatalog globalConfigs,
            Profiles profiles, Relations relations, SwapBindings swapBindings,
            GlobalPreferences preferences, CommandRegistry commands) {
        WebUiFeature webUi = new WebUiFeature(profileConfigs, globalConfigs, profiles, relations,
                swapBindings, preferences, commands, language);
        components.add(webUi);
        return webUi;
    }

    // Category: Provider
    private DenickFeature registerDenick(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, PitContext pitContext, TabPresence presence,
            PlayerNameCache playerNames, NickTracker nicks, PlayerEntityTracker players,
            PlayerEquipmentAccess equipment, CommandRegistry commands, Path path) {
        DenickConfig config = new DenickConfig();
        profileConfigs.register(config);
        DenickFeature denick = new DenickFeature(minecraft, client, profileConfigs, config, session,
                pitContext, presence, playerNames, nicks, players, equipment, commands, language,
                path, (DenickNamesBinding) minecraft);
        components.add(denick);
        return denick;
    }

    private TelebowPrediction registerTelebowPrediction(Minecraft minecraft, ClientSession session,
            ConfigCatalog profileConfigs, RelationLookup relations, ArrowTracker arrows,
            PlayerEntityTracker players, PitContext pit, Listeners<IntConsumer> latencySamples) {
        TelebowPredictionConfig config = new TelebowPredictionConfig();
        profileConfigs.register(config);
        latencySamples.add(config::applyLatency);
        TelebowPredictionFeature prediction = new TelebowPredictionFeature(minecraft, session,
                profileConfigs, config, relations, arrows, players, pit);
        components.add(prediction);
        return prediction;
    }

    private TimerTracking registerTimerTracking(Minecraft minecraft, ClientSession session,
            ConfigCatalog profileConfigs, RelationLookup relations, ArrowTracker arrows,
            PlayerEntityTracker players, PlayerEquipmentAccess equipment, PitContext pit,
            Listeners<IntConsumer> latencySamples) {
        TimerTrackingConfig config = new TimerTrackingConfig();
        profileConfigs.register(config);
        latencySamples.add(config::applyLatency);
        TimerTrackingFeature timers = new TimerTrackingFeature(minecraft, session, profileConfigs,
                config, relations, arrows, players, equipment, pit);
        components.add(timers);
        return timers;
    }

    // Features
    // Category: Client
    private void registerDiscordRpc(ConfigCatalog globalConfigs, GlobalConfig config) {
        components.add(new DiscordRpcFeature(globalConfigs, config, DiscordIpcConnection::open));
    }

    private void registerHudEditor(HudRegistry hudRegistry, CommandRegistry commands,
            ConfigCatalog profileConfigs, Profiles profiles, GlobalConfig config, WebUi webUi) {
        components.add(new HudEditorFeature(hudRegistry, commands, language, profileConfigs,
                profiles, config.keybind()::get, webUi));
    }

    // Category: Combat
    private void registerAutoClicker(Minecraft minecraft, ConfigCatalog profileConfigs,
            InputBlocker input) {
        AutoClickerConfig config = new AutoClickerConfig();
        profileConfigs.register(config);
        components.add(new AutoClickerFeature(minecraft, config, input));
    }

    private void registerAutoSprint(ConfigCatalog profileConfigs, AutoSprintBinding binding) {
        AutoSprintConfig config = new AutoSprintConfig();
        profileConfigs.register(config);
        components.add(new AutoSprintFeature(config, binding));
    }

    private void registerAutoUse(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, InputBlocker input, InputTicks inputTicks,
            MinecraftActions actions) {
        AutoUseConfig config = new AutoUseConfig();
        profileConfigs.register(config);
        components.add(new AutoUseFeature(minecraft, profileConfigs, config, session, input,
                inputTicks, actions, language));
    }

    private void registerEnhancedMlb(ConfigCatalog profileConfigs, EnhancedMlbBinding binding) {
        EnhancedMlbConfig config = new EnhancedMlbConfig();
        profileConfigs.register(config);
        components.add(new EnhancedMlbFeature(config, binding));
    }

    private void registerEnhancedTelebow(Minecraft minecraft, ConfigCatalog profileConfigs,
            EnhancedTelebowBinding binding, ArrowTracker arrows, TelebowPrediction prediction) {
        EnhancedTelebowConfig config = new EnhancedTelebowConfig();
        profileConfigs.register(config);
        components.add(new EnhancedTelebowFeature(minecraft, profileConfigs, config, binding,
                arrows, prediction));
    }

    private void registerNoJumpDelay(ConfigCatalog profileConfigs, NoJumpDelayBinding binding) {
        NoJumpDelayConfig config = new NoJumpDelayConfig();
        profileConfigs.register(config);
        components.add(new NoJumpDelayFeature(config, binding));
    }

    private void registerSmartBlock(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, SmartBlockBinding binding, InputTicks inputTicks) {
        SmartBlockConfig config = new SmartBlockConfig();
        profileConfigs.register(config);
        components.add(new SmartBlockFeature(minecraft, profileConfigs, config, session, binding,
                inputTicks));
    }

    // Category: Render
    private void registerChams(Minecraft minecraft, ConfigCatalog profileConfigs) {
        ChamsConfig config = new ChamsConfig();
        profileConfigs.register(config);
        components.add(new ChamsFeature(minecraft.getRenderManager(), config));
    }

    private void registerEventList(ConfigCatalog profileConfigs, HudRegistry hudRegistry,
            CommandRegistry commands) {
        EventListConfig config = new EventListConfig();
        profileConfigs.register(config);
        components
                .add(new EventListFeature(profileConfigs, config, hudRegistry, commands, language));
    }

    private void registerFocus(Minecraft minecraft, ConfigCatalog profileConfigs,
            InputBlocker input, RelationLookup relations, PlayerNameCache playerNames) {
        FocusConfig config = new FocusConfig();
        profileConfigs.register(config);
        components.add(new FocusFeature(minecraft, profileConfigs, config, input, relations,
                playerNames, language, (PlayerOpacity.Binding) minecraft));
    }

    private void registerFreeCamera(Minecraft minecraft, ConfigCatalog profileConfigs,
            InputBlocker input, FreeCameraBinding binding) {
        FreeCameraConfig config = new FreeCameraConfig();
        profileConfigs.register(config);
        components.add(new FreeCameraFeature(minecraft, profileConfigs, config, input, binding));
    }

    private void registerGamma(ConfigCatalog profileConfigs, GammaBinding binding) {
        GammaConfig config = new GammaConfig();
        profileConfigs.register(config);
        components.add(new GammaFeature(profileConfigs, config, binding));
    }

    private void registerItemEsp(ConfigCatalog profileConfigs, ClientSession session,
            SidebarCache sidebar, TextureState textures) {
        ItemEspConfig config = new ItemEspConfig();
        profileConfigs.register(config);
        components.add(new ItemEspFeature(profileConfigs, config, session, sidebar, textures));
    }

    private void registerNametag(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, PlayerEquipmentAccess equipment, DenickNames denickNames,
            NickTracker nicks, TimerTracking timers, TelebowPrediction prediction,
            TextureState textures) {
        NametagConfig config = new NametagConfig();
        profileConfigs.register(config);
        components.add(new NametagFeature(minecraft, profileConfigs, config, session, equipment,
                denickNames, nicks, timers, prediction, (NametagNamesBinding) minecraft, textures));
    }

    private void registerPlayerEsp(ConfigCatalog profileConfigs, ClientSession session,
            TabPresence presence, RelationLookup relations, PlayerEntityTracker players,
            PlayerEquipmentAccess equipment, TextureState textures) {
        PlayerEspConfig config = new PlayerEspConfig();
        profileConfigs.register(config);
        components.add(new PlayerEspFeature(profileConfigs, config, session, presence, relations,
                players, equipment, textures));
    }

    private void registerPlayerList(ConfigCatalog profileConfigs, PlayerNameCache playerNames,
            PlayerEntityTracker players, PlayerEquipmentAccess playerEquipment,
            PitContext pitContext, HudRegistry hudRegistry, RelationLookup relations,
            TabPresence presence, DenickNames denickNames, NickTracker nicks) {
        PlayerListConfig config = new PlayerListConfig();
        profileConfigs.register(config);
        components.add(new PlayerListFeature(profileConfigs, config, playerNames, players,
                playerEquipment, pitContext, hudRegistry, relations, presence, language,
                denickNames, nicks));
    }

    private void registerRingHelper(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, PitContext pitContext, TextureState textures) {
        RingHelperConfig config = new RingHelperConfig();
        profileConfigs.register(config);
        components.add(new RingHelperFeature(minecraft, profileConfigs, config, session, pitContext,
                textures));
    }

    private void registerTelebowLanding(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, ArrowTracker arrows, RelationLookup relations,
            TextureState textures, TelebowPrediction prediction) {
        TelebowLandingConfig config = new TelebowLandingConfig();
        profileConfigs.register(config);
        components.add(new TelebowLandingFeature(minecraft, profileConfigs, config, session, arrows,
                relations, textures, prediction));
    }

    private void registerTimers(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, PlayerNameCache playerNames, HudRegistry hudRegistry,
            TimerTracking timers, TelebowPrediction prediction) {
        TimersConfig config = new TimersConfig();
        profileConfigs.register(config);
        components.add(new TimersFeature(minecraft, profileConfigs, config, session, playerNames,
                hudRegistry, timers, prediction));
    }

    private void registerTooltip(ConfigCatalog profileConfigs) {
        TooltipConfig config = new TooltipConfig();
        profileConfigs.register(config);
        components.add(new TooltipFeature(profileConfigs, config));
    }

    // Category: Misc
    private void registerAutoDenick(ConfigCatalog profileConfigs, DenickAutomation denick) {
        AutoDenickConfig config = new AutoDenickConfig();
        profileConfigs.register(config);
        components.add(new AutoDenickFeature(profileConfigs, config, denick));
    }

    private void registerAutoFish(ConfigCatalog profileConfigs, ClientSession session,
            MinecraftActions actions) {
        AutoFishConfig config = new AutoFishConfig();
        profileConfigs.register(config);
        components.add(new AutoFishFeature(profileConfigs, config, session, actions));
    }

    private void registerAutoQuickMath(ConfigCatalog profileConfigs) {
        AutoQuickMathConfig config = new AutoQuickMathConfig();
        profileConfigs.register(config);
        components.add(new AutoQuickMathFeature(profileConfigs, config));
    }

    private void registerBanAlert(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, TabPresence presence) {
        BanAlertConfig config = new BanAlertConfig();
        profileConfigs.register(config);
        components.add(new BanAlertFeature(minecraft, profileConfigs, config, session, presence,
                language));
    }

    private void registerChatMacro(Minecraft minecraft, ConfigCatalog profileConfigs,
            ClientSession session, SidebarCache sidebar, InputBlocker input,
            CommandRegistry commands, Path path) {
        ChatMacroConfig config = new ChatMacroConfig();
        profileConfigs.register(config);
        components.add(new ChatMacroFeature(minecraft, client, profileConfigs, config, session,
                sidebar, input, commands, language, path));
    }

    // Category: Patch
    private void registerCommandFix(ConfigCatalog profileConfigs, CommandFixBinding binding) {
        CommandFixConfig config = new CommandFixConfig();
        profileConfigs.register(config);
        components.add(new CommandFixFeature(config, binding));
    }

    private void registerFontCacheFix(ConfigCatalog profileConfigs, FontCacheFixBinding binding) {
        FontCacheFixConfig config = new FontCacheFixConfig();
        profileConfigs.register(config);
        components.add(new FontCacheFixFeature(profileConfigs, config, binding));
    }

    private void registerResourceLeakFix(ConfigCatalog profileConfigs,
            ResourceLeakFixBinding binding) {
        ResourceLeakFixConfig config = new ResourceLeakFixConfig();
        profileConfigs.register(config);
        components.add(new ResourceLeakFixFeature(config, binding));
    }

    private void registerScoreboardFix(ConfigCatalog profileConfigs, ScoreboardFixBinding binding) {
        ScoreboardFixConfig config = new ScoreboardFixConfig();
        profileConfigs.register(config);
        components.add(new ScoreboardFixFeature(config, binding));
    }

    public void start() {
        client.check();
        if (started) {
            return;
        }
        try {
            for (ClientLifecycle component : components) {
                // Add it first so we can clean up even if start() fails.
                startedComponents.add(component);
                component.start();
            }
            started = true;
            shutdown.bindClientShutdown(this::stop);
        } catch (RuntimeException failure) {
            stopStartedComponents();
            throw failure;
        }
    }

    public void stop() {
        client.check();
        shutdown.bindClientShutdown(null);
        stopStartedComponents();
        started = false;
    }

    private void stopStartedComponents() {
        // Consumers still need their dependencies during stop().
        for (int index = startedComponents.size() - 1; index >= 0; index--) {
            ClientLifecycle component = startedComponents.get(index);
            try {
                component.stop();
            } catch (RuntimeException failure) {
                LOGGER.warn("Failed to stop component {}", component.getClass().getName(), failure);
            }
        }
        startedComponents.clear();
    }
}
