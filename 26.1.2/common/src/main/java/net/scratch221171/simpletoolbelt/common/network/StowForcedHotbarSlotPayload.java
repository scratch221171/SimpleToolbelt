package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.jspecify.annotations.NonNull;

// C2S
public record StowForcedHotbarSlotPayload(UUID beltId) implements CustomPacketPayload {

    public static final Type<StowForcedHotbarSlotPayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.STOW_FORCED_HOTBAR_SLOT));

    public static final StreamCodec<RegistryFriendlyByteBuf, StowForcedHotbarSlotPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, StowForcedHotbarSlotPayload::beltId, StowForcedHotbarSlotPayload::new);

    public static void handle(StowForcedHotbarSlotPayload payload, ServerPlayer player) {
        if (!player.isSpectator()) ToolbeltItem.stowForcedHotbarSlot(player, payload.beltId());
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
