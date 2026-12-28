package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

// C2S
public record PickFromBeltPayload(ItemStack stack) implements STPayload {
    public PickFromBeltPayload(FriendlyByteBuf buffer) {
        this(buffer.readItem());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeItem(stack);
    }

    public static void handle(PickFromBeltPayload payload, ServerPlayer player) {
        ToolbeltItem.pickFromBelt(player, payload.stack());
    }
}
