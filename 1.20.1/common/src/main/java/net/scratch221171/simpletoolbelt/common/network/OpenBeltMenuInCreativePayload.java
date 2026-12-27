package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

public record OpenBeltMenuInCreativePayload(UUID beltId) implements STPayload {
    public OpenBeltMenuInCreativePayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(beltId);
    }

    public static void handle(OpenBeltMenuInCreativePayload payload, ServerPlayer player) {
        STUtils.findBelt(player, payload.beltId()).ifPresent(belt -> ToolbeltItem.openMenuNextTick(player, belt));
    }
}
