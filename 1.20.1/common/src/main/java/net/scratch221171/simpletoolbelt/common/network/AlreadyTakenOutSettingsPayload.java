package net.scratch221171.simpletoolbelt.common.network;

import java.util.function.IntFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ByIdMap;
import net.scratch221171.simpletoolbelt.common.storage.SyncedClientSettings;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

public record AlreadyTakenOutSettingsPayload(ClientConfig.Behaviour.RadialMenu.AlreadyTakenOutMode mode)
        implements STPayload {
    public static final IntFunction<ClientConfig.Behaviour.RadialMenu.AlreadyTakenOutMode> BY_ID = ByIdMap.continuous(
            ClientConfig.Behaviour.RadialMenu.AlreadyTakenOutMode::getId,
            ClientConfig.Behaviour.RadialMenu.AlreadyTakenOutMode.values(),
            ByIdMap.OutOfBoundsStrategy.ZERO);

    public AlreadyTakenOutSettingsPayload(FriendlyByteBuf buffer) {
        this(BY_ID.apply(buffer.readVarInt()));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(mode.getId());
    }

    public static void handle(AlreadyTakenOutSettingsPayload payload, ServerPlayer player) {
        SyncedClientSettings.AlreadyTakenOutSettings.set(
                player, new SyncedClientSettings.AlreadyTakenOutSettings.Settings(payload.mode));
    }
}
