package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;

// S2C
public record SyncBeltContentsPayload(UUID id, ToolbeltContents contents) implements STPayload {
    public SyncBeltContentsPayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), ToolbeltContents.read(buffer));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(id);
        contents.write(buffer);
    }
}
