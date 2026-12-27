package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

public record OpenBeltMenuInCreativePayload(int slot) implements STPayload {
    public OpenBeltMenuInCreativePayload(FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slot);
    }

    public static void handle(OpenBeltMenuInCreativePayload payload, ServerPlayer player) {
        int slot = payload.slot();
        Inventory inv = player.getInventory();
        if (slot < 0 || slot >= inv.getContainerSize()) {
            return;
        }
        ItemStack beltStack = inv.getItem(slot);
        if (beltStack.getItem() instanceof ToolbeltItem) {
            ToolbeltItem.openMenuNextTick(player, beltStack);
        }
    }
}
