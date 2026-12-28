package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

/** @param target 道具を出すインベントリのスロット。ホットバーかオフハンド */
// C2S
public record PlaceBeltSlotPayload(UUID uuid, int slot, int target) implements STPayload {
    public PlaceBeltSlotPayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readVarInt(), buffer.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(uuid);
        buffer.writeVarInt(slot);
        buffer.writeVarInt(target);
    }

    public static void handle(PlaceBeltSlotPayload payload, ServerPlayer player) {
        if (!player.isSpectator()) ToolbeltItem.place(player, payload.uuid(), payload.slot(), payload.target());
    }
}
