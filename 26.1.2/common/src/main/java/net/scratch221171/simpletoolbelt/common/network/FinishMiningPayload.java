package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.AutoSwitchReturn;
import org.jspecify.annotations.NonNull;

// C2S
public record FinishMiningPayload() implements CustomPacketPayload {

    public static final Type<FinishMiningPayload> TYPE = new Type<>(STUtils.id(Const.ID.Payload.FINISH_MINING));

    public static final StreamCodec<RegistryFriendlyByteBuf, FinishMiningPayload> STREAM_CODEC =
            StreamCodec.unit(new FinishMiningPayload());

    public static void handle(FinishMiningPayload payload, ServerPlayer player) {
        AutoSwitchReturn.onFinishMining(player);
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
