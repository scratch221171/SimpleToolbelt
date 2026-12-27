package net.scratch221171.simpletoolbelt.client.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import net.scratch221171.simpletoolbelt.mixin.MultiPlayerGameModeInvoker;
import org.jspecify.annotations.Nullable;

public final class NeoClientPlatform implements STClientPlatform {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    @Override
    public void sendSelectedHotbarSlotToServer() {
        if (Minecraft.getInstance().gameMode instanceof MultiPlayerGameModeInvoker gameMode) {
            gameMode.simpletoolbelt$ensureHasSentCarriedItem();
        }
    }

    @Override
    public KeyMapping createInGameKeyMapping(String name, InputConstants.Type type, int keyCode, String category) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, type, keyCode, category);
    }

    @Override
    public boolean isActiveInGame(KeyMapping mapping) {
        return mapping.getKeyConflictContext().conflicts(KeyConflictContext.IN_GAME);
    }

    @Override
    public @Nullable Slot getHoveredSlot(AbstractContainerScreen<?> screen) {
        return screen.getSlotUnderMouse();
    }
}
