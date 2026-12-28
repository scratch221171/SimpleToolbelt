package net.scratch221171.simpletoolbelt.common.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.storage.SyncedClientSettings;

public record AutoSwitchSettingsPayload(List<String> entries, boolean allowEmptyHand) implements STPayload {
    private static final int MAX_ENTRY_LENGTH = 128;
    private static final int MAX_ENTRIES = 200;

    /** 上限を超えたまま送ると接続が切れる */
    public AutoSwitchSettingsPayload {
        entries = entries.stream()
                .filter(entry -> entry.length() <= MAX_ENTRY_LENGTH)
                .limit(MAX_ENTRIES)
                .toList();
    }

    public AutoSwitchSettingsPayload(FriendlyByteBuf buffer) {
        this(
                buffer.readCollection(
                        FriendlyByteBuf.limitValue(ArrayList::new, MAX_ENTRIES), b -> b.readUtf(MAX_ENTRY_LENGTH)),
                buffer.readBoolean());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeCollection(entries, (b, entry) -> b.writeUtf(entry, MAX_ENTRY_LENGTH));
        buffer.writeBoolean(allowEmptyHand);
    }

    public static void handle(AutoSwitchSettingsPayload payload, ServerPlayer player) {
        SyncedClientSettings.AutoSwitchSettings.set(
                player,
                new SyncedClientSettings.AutoSwitchSettings.Settings(
                        List.copyOf(payload.entries()), payload.allowEmptyHand()));
    }
}
