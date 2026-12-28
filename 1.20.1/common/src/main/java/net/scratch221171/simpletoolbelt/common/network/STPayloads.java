package net.scratch221171.simpletoolbelt.common.network;

import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.scratch221171.simpletoolbelt.client.ClientBeltActions;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;

public class STPayloads {
    /** ハンドラーは、受信側のメインスレッドで呼ぶこと。サーバー側では{@link #handleOnServer}を通す */
    public interface Registrar {
        <T extends STPayload> void toServer(
                Class<T> type, Function<FriendlyByteBuf, T> reader, BiConsumer<T, ServerPlayer> handler);

        <T extends STPayload> void toClient(
                Class<T> type, Function<FriendlyByteBuf, T> reader, BiConsumer<T, Player> handler);
    }

    /** 切断後はプレイヤーが保存済みで、アイテムを渡すと失われるため、何もしない */
    public static <T> void handleOnServer(T payload, ServerPlayer player, BiConsumer<T, ServerPlayer> handler) {
        if (!player.hasDisconnected()) handler.accept(payload, player);
    }

    public static void registerAll(Registrar registrar) {
        registrar.toServer(SelectBeltSlotPayload.class, SelectBeltSlotPayload::new, SelectBeltSlotPayload::handle);
        registrar.toServer(
                ScrollToBeltSlotPayload.class, ScrollToBeltSlotPayload::new, ScrollToBeltSlotPayload::handle);
        registrar.toServer(
                StowForcedHotbarSlotPayload.class,
                StowForcedHotbarSlotPayload::new,
                StowForcedHotbarSlotPayload::handle);
        registrar.toServer(PlaceBeltSlotPayload.class, PlaceBeltSlotPayload::new, PlaceBeltSlotPayload::handle);
        registrar.toServer(PickFromBeltPayload.class, PickFromBeltPayload::new, PickFromBeltPayload::handle);
        registrar.toServer(FinishMiningPayload.class, FinishMiningPayload::new, FinishMiningPayload::handle);
        registrar.toServer(
                ReturnToPreviousPayload.class, ReturnToPreviousPayload::new, ReturnToPreviousPayload::handle);
        registrar.toServer(
                RequestBeltContentsPayload.class, RequestBeltContentsPayload::new, RequestBeltContentsPayload::handle);
        registrar.toServer(
                OpenBeltMenuInCreativePayload.class,
                OpenBeltMenuInCreativePayload::new,
                OpenBeltMenuInCreativePayload::handle);
        registrar.toServer(
                InsertInCreativePayload.class, InsertInCreativePayload::new, InsertInCreativePayload::handle);
        registrar.toServer(
                ToggleAutoSwitchPayload.class, ToggleAutoSwitchPayload::new, ToggleAutoSwitchPayload::handle);
        registrar.toServer(
                AutoSwitchSettingsPayload.class, AutoSwitchSettingsPayload::new, AutoSwitchSettingsPayload::handle);
        registrar.toServer(
                ForcedHotbarSlotSettingsPayload.class,
                ForcedHotbarSlotSettingsPayload::new,
                ForcedHotbarSlotSettingsPayload::handle);
        registrar.toServer(
                AlreadyTakenOutSettingsPayload.class,
                AlreadyTakenOutSettingsPayload::new,
                AlreadyTakenOutSettingsPayload::handle);

        registrar.toClient(
                SyncBeltContentsPayload.class,
                SyncBeltContentsPayload::new,
                // client依存防止のため、ラムダのまま
                (payload, player) -> ClientBeltCache.handleSync(payload, player));
        registrar.toClient(
                CreativeInsertResultPayload.class,
                CreativeInsertResultPayload::new,
                (payload, player) -> ClientBeltActions.onInsertedInCreative(payload.insertedCount()));
    }
}
