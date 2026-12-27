package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

// C2S
public record RequestBeltContentsPayload(UUID id) implements STPayload {
    public RequestBeltContentsPayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(id);
    }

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
}
