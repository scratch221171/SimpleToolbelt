package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.FriendlyByteBuf;

// S2C
public record CreativeInsertResultPayload(int insertedCount) implements STPayload {
    public CreativeInsertResultPayload(FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(insertedCount);
    }
}
