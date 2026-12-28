package net.scratch221171.simpletoolbelt;

import java.util.function.BiConsumer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.scratch221171.simpletoolbelt.common.STEvents;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.STPayloads;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STRegistries;
import net.scratch221171.simpletoolbelt.compat.trinkets.ToolbeltTrinket;
import net.scratch221171.simpletoolbelt.config.VersionedModConfigs;
import net.scratch221171.simpletoolbelt.mdk.config.PlatformConfigRegistrar;
import net.scratch221171.simpletoolbelt.mdk.config.VersionedConfigSpec;
import net.scratch221171.simpletoolbelt.platform.FabricPlatform;
import net.scratch221171.simpletoolbelt.server.command.STCommands;

public class SimpleToolbelt implements ModInitializer {
    @Override
    public void onInitialize() {
        Const.LOGGER.debug(Const.INITIALIZING, STUtils.id("26.1.2-fabric"));
        PlatformConfigRegistrar.registerAll(Const.MOD_ID, VersionedConfigSpec.bindAll(VersionedModConfigs.ALL));

        STRegistries.init();
        if (FabricLoader.getInstance().isModLoaded("trinkets_updated")) ToolbeltTrinket.register();
        FabricPlatform.registerAttachments();
        registerPayloads();

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> output.insertAfter(
                        Items.LEAD,
                        STItems.TOOLBELT.get(),
                        STItems.NETHERITE_TOOLBELT.get(),
                        STItems.MENU_OPENER.get()));
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> STCommands.register(dispatcher));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> STEvents.onLogout(handler.player));
        EnchantmentEvents.ALLOW_ENCHANTING.register(
                (enchantment, target, context) -> target.getItem() instanceof ToolbeltItem
                                && context == EnchantingContext.ACCEPTABLE
                                && enchantment.is(Enchantments.MENDING)
                        ? TriState.TRUE
                        : TriState.DEFAULT);
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (player instanceof ServerPlayer serverPlayer) STEvents.onStartDestroyBlock(serverPlayer, level, pos);
            return InteractionResult.PASS;
        });
    }

    private static void registerPayloads() {
        STPayloads.registerAll(new STPayloads.Registrar() {
            @Override
            public <T extends CustomPacketPayload> void toServer(
                    CustomPacketPayload.Type<T> type,
                    StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                    BiConsumer<T, ServerPlayer> handler) {
                PayloadTypeRegistry.serverboundPlay().register(type, codec);
                ServerPlayNetworking.registerGlobalReceiver(
                        type, (payload, context) -> STPayloads.handleOnServer(payload, context.player(), handler));
            }

            @Override
            public <T extends CustomPacketPayload> void toClient(
                    CustomPacketPayload.Type<T> type,
                    StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                    BiConsumer<T, Player> handler) {
                PayloadTypeRegistry.clientboundPlay().register(type, codec);
            }
        });
    }
}
