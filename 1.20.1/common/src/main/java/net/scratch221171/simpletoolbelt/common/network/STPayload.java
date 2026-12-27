package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.FriendlyByteBuf;

public interface STPayload {
    void write(FriendlyByteBuf buffer);
}
