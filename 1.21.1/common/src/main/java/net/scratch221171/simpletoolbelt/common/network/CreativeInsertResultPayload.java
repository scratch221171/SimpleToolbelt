package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import org.jspecify.annotations.NonNull;

// S2C
public record CreativeInsertResultPayload(int insertedCount) implements CustomPacketPayload {
    public static final Type<CreativeInsertResultPayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.CREATIVE_INSERT_RESULT));

    public static final StreamCodec<RegistryFriendlyByteBuf, CreativeInsertResultPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    CreativeInsertResultPayload::insertedCount,
                    CreativeInsertResultPayload::new);

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
