package net.scratch221171.simpletoolbelt.common.network;

import java.util.function.BiConsumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.scratch221171.simpletoolbelt.client.ClientBeltActions;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;

public class STPayloads {

    /** ハンドラーは、受信側のメインスレッドで呼ぶこと。サーバー側では{@link #handleOnServer}を通す */
    public interface Registrar {
        <T extends CustomPacketPayload> void toServer(
                CustomPacketPayload.Type<T> type,
                StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                BiConsumer<T, ServerPlayer> handler);

        <T extends CustomPacketPayload> void toClient(
                CustomPacketPayload.Type<T> type,
                StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                BiConsumer<T, Player> handler);
    }

    /** 切断後はプレイヤーが保存済みで、アイテムを渡すと失われるため、何もしない */
    public static <T> void handleOnServer(T payload, ServerPlayer player, BiConsumer<T, ServerPlayer> handler) {
        if (!player.hasDisconnected()) handler.accept(payload, player);
    }

    public static void registerAll(Registrar registrar) {
        registrar.toServer(
                SelectBeltSlotPayload.TYPE, SelectBeltSlotPayload.STREAM_CODEC, SelectBeltSlotPayload::handle);
        registrar.toServer(
                ScrollToBeltSlotPayload.TYPE, ScrollToBeltSlotPayload.STREAM_CODEC, ScrollToBeltSlotPayload::handle);
        registrar.toServer(
                StowForcedHotbarSlotPayload.TYPE,
                StowForcedHotbarSlotPayload.STREAM_CODEC,
                StowForcedHotbarSlotPayload::handle);
        registrar.toServer(PlaceBeltSlotPayload.TYPE, PlaceBeltSlotPayload.STREAM_CODEC, PlaceBeltSlotPayload::handle);
        registrar.toServer(PickFromBeltPayload.TYPE, PickFromBeltPayload.STREAM_CODEC, PickFromBeltPayload::handle);
        registrar.toServer(FinishMiningPayload.TYPE, FinishMiningPayload.STREAM_CODEC, FinishMiningPayload::handle);
        registrar.toServer(
                ReturnToPreviousPayload.TYPE, ReturnToPreviousPayload.STREAM_CODEC, ReturnToPreviousPayload::handle);
        registrar.toServer(
                RequestBeltContentsPayload.TYPE,
                RequestBeltContentsPayload.STREAM_CODEC,
                RequestBeltContentsPayload::handle);
        registrar.toServer(
                OpenBeltMenuInCreativePayload.TYPE,
                OpenBeltMenuInCreativePayload.STREAM_CODEC,
                OpenBeltMenuInCreativePayload::handle);
        registrar.toServer(
                InsertInCreativePayload.TYPE, InsertInCreativePayload.STREAM_CODEC, InsertInCreativePayload::handle);
        registrar.toServer(
                ToggleAutoSwitchPayload.TYPE, ToggleAutoSwitchPayload.STREAM_CODEC, ToggleAutoSwitchPayload::handle);
        registrar.toServer(
                AutoSwitchSettingsPayload.TYPE,
                AutoSwitchSettingsPayload.STREAM_CODEC,
                AutoSwitchSettingsPayload::handle);
        registrar.toServer(
                ForcedHotbarSlotSettingsPayload.TYPE,
                ForcedHotbarSlotSettingsPayload.STREAM_CODEC,
                ForcedHotbarSlotSettingsPayload::handle);
        registrar.toServer(
                AlreadyTakenOutSettingsPayload.TYPE,
                AlreadyTakenOutSettingsPayload.STREAM_CODEC,
                AlreadyTakenOutSettingsPayload::handle);
        registrar.toClient(
                SyncBeltContentsPayload.TYPE,
                SyncBeltContentsPayload.STREAM_CODEC,
                // client依存防止のため、ラムダのまま
                (payload, player) -> ClientBeltCache.handleSync(payload, player));
        registrar.toClient(
                CreativeInsertResultPayload.TYPE,
                CreativeInsertResultPayload.STREAM_CODEC,
                (payload, player) -> ClientBeltActions.onInsertedInCreative(payload.insertedCount()));
    }
}
