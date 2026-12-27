package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import net.scratch221171.simpletoolbelt.platform.STPlatform;
import org.jspecify.annotations.NonNull;

// C2S
public record RequestBeltContentsPayload(UUID id) implements CustomPacketPayload {
    public static final Type<RequestBeltContentsPayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.REQUEST_BELT_CONTENTS));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestBeltContentsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, RequestBeltContentsPayload::id, RequestBeltContentsPayload::new);

    public static void handle(RequestBeltContentsPayload payload, ServerPlayer player) {
        ToolbeltStorage storage = ToolbeltStorage.get(player.server);
        // チェスト内など手元にないベルトは、保存済みの内容をそのまま返す
        ToolbeltContents contents = STUtils.findBelt(player, payload.id())
                .map(stack -> storage.resolve(player, payload.id(), stack))
                .orElseGet(() -> storage.getOrNull(payload.id()));
        if (contents != null) {
            STPlatform.INSTANCE.sendToPlayer(player, new SyncBeltContentsPayload(payload.id(), contents));
        }
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
