package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.jspecify.annotations.NonNull;

// C2S
public record ScrollToBeltSlotPayload(UUID uuid, int slot) implements CustomPacketPayload {

    public static final Type<ScrollToBeltSlotPayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.SCROLL_TO_BELT_SLOT));

    public static final StreamCodec<RegistryFriendlyByteBuf, ScrollToBeltSlotPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    ScrollToBeltSlotPayload::uuid,
                    ByteBufCodecs.VAR_INT,
                    ScrollToBeltSlotPayload::slot,
                    ScrollToBeltSlotPayload::new);

    public static void handle(ScrollToBeltSlotPayload payload, ServerPlayer player) {
        if (!player.isSpectator()) ToolbeltItem.equipByScroll(player, payload.uuid(), payload.slot());
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
