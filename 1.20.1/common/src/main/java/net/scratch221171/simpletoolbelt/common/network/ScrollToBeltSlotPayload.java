package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

// C2S
public record ScrollToBeltSlotPayload(UUID uuid, int slot) implements STPayload {
    public ScrollToBeltSlotPayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(uuid);
        buffer.writeVarInt(slot);
    }

    public static void handle(ScrollToBeltSlotPayload payload, ServerPlayer player) {
        if (!player.isSpectator()) ToolbeltItem.equipByScroll(player, payload.uuid(), payload.slot());
    }
}
