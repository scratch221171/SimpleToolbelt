package net.scratch221171.simpletoolbelt.client.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.scratch221171.simpletoolbelt.mixin.MultiPlayerGameModeInvoker;

public final class NeoClientPlatform implements STClientPlatform {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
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
        return new KeyMapping(name, KeyConflictContext.IN_GAME, type, keyCode, category);
    }

    @Override
    public boolean isActiveInGame(KeyMapping mapping) {
        return mapping.getKeyConflictContext().conflicts(KeyConflictContext.IN_GAME);
    }

    @Override
    public void addGuiElement(GuiGraphicsExtractor graphics, GuiElementRenderState element) {
        graphics.submitGuiElementRenderState(element);
    }
}
