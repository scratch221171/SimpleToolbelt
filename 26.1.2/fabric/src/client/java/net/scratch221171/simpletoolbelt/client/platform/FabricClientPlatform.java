package net.scratch221171.simpletoolbelt.client.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.scratch221171.simpletoolbelt.client.mixin.GuiGraphicsExtractorAccessor;
import net.scratch221171.simpletoolbelt.client.mixin.MultiPlayerGameModeInvoker;

public final class FabricClientPlatform implements STClientPlatform {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        // NeoForgeと違い、このmodのないサーバーにも接続できる
        if (ClientPlayNetworking.canSend(payload.type())) ClientPlayNetworking.send(payload);
    }

    @Override
    public void sendSelectedHotbarSlotToServer() {
        if (Minecraft.getInstance().gameMode instanceof MultiPlayerGameModeInvoker gameMode) {
            gameMode.simpletoolbelt$ensureHasSentCarriedItem();
        }
    }

    @Override
    public KeyMapping createInGameKeyMapping(
            String name, InputConstants.Type type, int keyCode, KeyMapping.Category category) {
        return new KeyMapping(name, type, keyCode, category);
    }

    @Override
    public boolean isActiveInGame(KeyMapping mapping) {
        return true;
    }

    @Override
    public void addGuiElement(GuiGraphicsExtractor graphics, GuiElementRenderState element) {
        ((GuiGraphicsExtractorAccessor) graphics)
                .simpletoolbelt$getGuiRenderState()
                .addGuiElement(element);
    }
}
