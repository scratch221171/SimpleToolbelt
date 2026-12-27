package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

// C2S
public record StowForcedHotbarSlotPayload(UUID beltId) implements STPayload {
    public StowForcedHotbarSlotPayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(beltId);
    }

    public static void handle(StowForcedHotbarSlotPayload payload, ServerPlayer player) {
        if (!player.isSpectator()) ToolbeltItem.stowForcedHotbarSlot(player, payload.beltId());
    }
}
