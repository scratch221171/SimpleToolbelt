package net.scratch221171.simpletoolbelt.client.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.Slot;
import net.scratch221171.simpletoolbelt.platform.ServiceLookup;
import org.jspecify.annotations.Nullable;

public interface STClientPlatform {
    STClientPlatform INSTANCE = ServiceLookup.find(STClientPlatform.class);

    void sendToServer(CustomPacketPayload payload);

    void sendSelectedHotbarSlotToServer();

    KeyMapping createInGameKeyMapping(String name, InputConstants.Type type, int keyCode, String category);

    boolean isActiveInGame(KeyMapping mapping);

    @Nullable Slot getHoveredSlot(AbstractContainerScreen<?> screen);
}
