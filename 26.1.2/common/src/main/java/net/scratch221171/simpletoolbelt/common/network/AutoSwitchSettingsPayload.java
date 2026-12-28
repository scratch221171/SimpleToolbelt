package net.scratch221171.simpletoolbelt.common.network;

import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.storage.SyncedClientSettings;
import org.jspecify.annotations.NonNull;

public record AutoSwitchSettingsPayload(List<String> entries, boolean allowEmptyHand) implements CustomPacketPayload {
    private static final int MAX_ENTRY_LENGTH = 128;
    private static final int MAX_ENTRIES = 200;

    public static final Type<AutoSwitchSettingsPayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.AUTO_SWITCH_SETTINGS));

    public static final StreamCodec<ByteBuf, AutoSwitchSettingsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MAX_ENTRY_LENGTH).apply(ByteBufCodecs.list(MAX_ENTRIES)),
            AutoSwitchSettingsPayload::entries,
            ByteBufCodecs.BOOL,
            AutoSwitchSettingsPayload::allowEmptyHand,
            AutoSwitchSettingsPayload::new);

    /** 上限を超えたまま送ると接続が切れる */
    public AutoSwitchSettingsPayload {
        entries = entries.stream()
                .filter(entry -> entry.length() <= MAX_ENTRY_LENGTH)
                .limit(MAX_ENTRIES)
                .toList();
    }

    public static void handle(AutoSwitchSettingsPayload payload, ServerPlayer player) {
        SyncedClientSettings.AutoSwitchSettings.set(
                player,
                new SyncedClientSettings.AutoSwitchSettings.Settings(
                        List.copyOf(payload.entries()), payload.allowEmptyHand()));
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
