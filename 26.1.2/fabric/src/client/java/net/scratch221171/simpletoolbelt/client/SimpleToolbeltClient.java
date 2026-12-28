package net.scratch221171.simpletoolbelt.client;

import fuzs.forgeconfigapiport.fabric.api.v5.ModConfigEvents;
import fuzs.forgeconfigapiport.fabric.api.v5.client.ConfigScreenFactoryRegistry;
import java.util.function.BiConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.gui.ToolbeltScreen;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudLayer;
import net.scratch221171.simpletoolbelt.client.mdk.config.KeyedConfigScreen;
import net.scratch221171.simpletoolbelt.client.network.ClientSettingsSync;
import net.scratch221171.simpletoolbelt.client.tooltip.ClientToolbeltTooltip;
import net.scratch221171.simpletoolbelt.client.tooltip.ToolbeltTooltip;
import net.scratch221171.simpletoolbelt.common.network.STPayloads;
import net.scratch221171.simpletoolbelt.common.registry.STMenus;
import net.scratch221171.simpletoolbelt.platform.FabricPlatform;

public class SimpleToolbeltClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricPlatform.setShiftKeyState(() -> Minecraft.getInstance().hasShiftDown());
        ConfigScreenFactoryRegistry.INSTANCE.register(
                Const.MOD_ID, (modId, parent) -> new ConfigurationScreen(modId, parent, KeyedConfigScreen::new));
        ModConfigEvents.reloading(Const.MOD_ID).register(config -> {
            if (config.getType() == ModConfig.Type.CLIENT) ClientSettingsSync.sendToServer();
        });

        MenuScreens.register(STMenus.TOOLBELT.get(), ToolbeltScreen::new);
        ClientTooltipComponentCallback.EVENT.register(
                data -> data instanceof ToolbeltTooltip tooltip ? new ClientToolbeltTooltip(tooltip) : null);

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                ToolbeltHudLayer.ID,
                (graphics, delta) -> ToolbeltHudLayer.extract(graphics));

        STKeyMappings.ALL.forEach(KeyMappingHelper::registerKeyMapping);
        registerPayloadReceivers();
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (level.isClientSide()) MiningTracker.onStartMining();
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> STClientEvents.onClientTick());
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> STClientEvents.onLogin());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(STClientEvents::onLogout));
    }

    private static void registerPayloadReceivers() {
        STPayloads.registerAll(new STPayloads.Registrar() {
            @Override
            public <T extends CustomPacketPayload> void toServer(
                    CustomPacketPayload.Type<T> type,
                    StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                    BiConsumer<T, ServerPlayer> handler) {}

            @Override
            public <T extends CustomPacketPayload> void toClient(
                    CustomPacketPayload.Type<T> type,
                    StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                    BiConsumer<T, Player> handler) {
                ClientPlayNetworking.registerGlobalReceiver(
                        type, (payload, context) -> handler.accept(payload, context.player()));
            }
        });
    }
}
