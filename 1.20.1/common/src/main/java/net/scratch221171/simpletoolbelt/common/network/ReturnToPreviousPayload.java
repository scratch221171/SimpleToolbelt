package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.item.SelectionReturn;

// C2S
public record ReturnToPreviousPayload() implements STPayload {
    public ReturnToPreviousPayload(FriendlyByteBuf buffer) {
        this();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {}

    public static void handle(ReturnToPreviousPayload payload, ServerPlayer player) {
        SelectionReturn.returnToPrevious(player);
    }
}
