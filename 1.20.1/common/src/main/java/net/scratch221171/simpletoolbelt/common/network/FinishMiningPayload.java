package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.item.AutoSwitchReturn;

// C2S
public record FinishMiningPayload() implements STPayload {
    public FinishMiningPayload(FriendlyByteBuf buffer) {
        this();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {}

    public static void handle(FinishMiningPayload payload, ServerPlayer player) {
        AutoSwitchReturn.onFinishMining(player);
    }
}
