package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

// C2S
public record SelectBeltSlotPayload(UUID uuid, int slot) implements STPayload {
    public static final int STOW_INDEX = -1;

    public SelectBeltSlotPayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(uuid);
        buffer.writeVarInt(slot);
    }

    public static void handle(SelectBeltSlotPayload payload, ServerPlayer player) {
        if (player.isSpectator()) return;
        ToolbeltItem.applySelection(
                player, payload.uuid(), payload.slot(), Component.translatable(Const.LangKey.Item.INVENTORY_FULL));
    }
}
