package net.scratch221171.simpletoolbelt;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.scratch221171.simpletoolbelt.common.STEvents;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STRegistries;
import net.scratch221171.simpletoolbelt.compat.trinkets.ToolbeltTrinket;
import net.scratch221171.simpletoolbelt.config.VersionedModConfigs;
import net.scratch221171.simpletoolbelt.mdk.config.PlatformConfigRegistrar;
import net.scratch221171.simpletoolbelt.mdk.config.VersionedConfigSpec;
import net.scratch221171.simpletoolbelt.network.FabricNetwork;
import net.scratch221171.simpletoolbelt.platform.FabricPlatform;
import net.scratch221171.simpletoolbelt.server.command.STCommands;

public class SimpleToolbelt implements ModInitializer {
    @Override
    public void onInitialize() {
        Const.LOGGER.debug(Const.INITIALIZING, STUtils.id("1.20.1-fabric"));
        PlatformConfigRegistrar.registerAll(Const.MOD_ID, VersionedConfigSpec.bindAll(VersionedModConfigs.ALL));

        STRegistries.init();
        if (FabricLoader.getInstance().isModLoaded("trinkets")) ToolbeltTrinket.register();
        FabricPlatform.registerAttachments();
        FabricNetwork.registerServerReceivers();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.addAfter(
                        Items.LEAD,
                        STItems.TOOLBELT.get(),
                        STItems.NETHERITE_TOOLBELT.get(),
                        STItems.MENU_OPENER.get()));
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> STCommands.register(dispatcher));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> STEvents.onLogout(handler.player));
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (player instanceof ServerPlayer serverPlayer) STEvents.onStartDestroyBlock(serverPlayer, level, pos);
            return InteractionResult.PASS;
        });
    }
}
