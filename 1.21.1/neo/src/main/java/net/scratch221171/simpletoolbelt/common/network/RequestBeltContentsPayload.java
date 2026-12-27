package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import org.jspecify.annotations.NonNull;

// C2S
public record RequestBeltContentsPayload(UUID id) implements CustomPacketPayload {
    public static final Type<RequestBeltContentsPayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.REQUEST_BELT_CONTENTS));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestBeltContentsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, RequestBeltContentsPayload::id, RequestBeltContentsPayload::new);

    public static void requestBeltContent(RequestBeltContentsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ToolbeltStorage storage = ToolbeltStorage.get(serverPlayer.server);
                // チェスト内など手元にないベルトは、保存済みの内容をそのまま返す
                ToolbeltContents contents = STUtils.findBelt(serverPlayer, payload.id())
                        .map(stack -> storage.resolve(serverPlayer, payload.id(), stack))
                        .orElseGet(() -> storage.getOrNull(payload.id()));
                if (contents != null) {
                    PacketDistributor.sendToPlayer(serverPlayer, new SyncBeltContentsPayload(payload.id(), contents));
                }
            }
        });
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
