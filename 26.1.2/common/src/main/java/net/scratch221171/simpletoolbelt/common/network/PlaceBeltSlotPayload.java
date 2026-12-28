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

/** @param target 道具を出すインベントリのスロット。ホットバーかオフハンド */
// C2S
public record PlaceBeltSlotPayload(UUID uuid, int slot, int target) implements CustomPacketPayload {

    public static final Type<PlaceBeltSlotPayload> TYPE = new Type<>(STUtils.id(Const.ID.Payload.PLACE_BELT_SLOT));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlaceBeltSlotPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            PlaceBeltSlotPayload::uuid,
            ByteBufCodecs.VAR_INT,
            PlaceBeltSlotPayload::slot,
            ByteBufCodecs.VAR_INT,
            PlaceBeltSlotPayload::target,
            PlaceBeltSlotPayload::new);

    public static void handle(PlaceBeltSlotPayload payload, ServerPlayer player) {
        if (!player.isSpectator()) ToolbeltItem.place(player, payload.uuid(), payload.slot(), payload.target());
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
