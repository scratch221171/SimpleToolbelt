package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.common.storage.SyncedClientSettings;

public record ForcedHotbarSlotSettingsPayload(int slot) implements STPayload {
    public ForcedHotbarSlotSettingsPayload(FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slot);
    }

    public static void handle(ForcedHotbarSlotSettingsPayload payload, ServerPlayer player) {
        SyncedClientSettings.ForcedHotbarSlotSettings.set(
                player, new SyncedClientSettings.ForcedHotbarSlotSettings.Settings(payload.slot));
    }
}
