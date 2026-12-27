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

public record OpenBeltMenuInCreativePayload(UUID beltId) implements CustomPacketPayload {

    public static final Type<OpenBeltMenuInCreativePayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.OPEN_BELT_MENU_IN_CREATIVE));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBeltMenuInCreativePayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, OpenBeltMenuInCreativePayload::beltId, OpenBeltMenuInCreativePayload::new);

    public static void handle(OpenBeltMenuInCreativePayload payload, ServerPlayer player) {
        STUtils.findBelt(player, payload.beltId()).ifPresent(belt -> ToolbeltItem.openMenuNextTick(player, belt));
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
