package net.scratch221171.simpletoolbelt.client.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.scratch221171.simpletoolbelt.platform.ServiceLookup;

public interface STClientPlatform {
    STClientPlatform INSTANCE = ServiceLookup.find(STClientPlatform.class);

    void sendToServer(CustomPacketPayload payload);

    void sendSelectedHotbarSlotToServer();

    KeyMapping createInGameKeyMapping(String name, InputConstants.Type type, int keyCode, String category);

    boolean isActiveInGame(KeyMapping mapping);
}
