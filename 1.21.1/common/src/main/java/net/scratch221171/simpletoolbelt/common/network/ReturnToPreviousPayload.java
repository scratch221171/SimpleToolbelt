package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.SelectionReturn;
import org.jspecify.annotations.NonNull;

// C2S
public record ReturnToPreviousPayload() implements CustomPacketPayload {

    public static final Type<ReturnToPreviousPayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.RETURN_TO_PREVIOUS));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReturnToPreviousPayload> STREAM_CODEC =
            StreamCodec.unit(new ReturnToPreviousPayload());

    public static void handle(ReturnToPreviousPayload payload, ServerPlayer player) {
        SelectionReturn.returnToPrevious(player);
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
