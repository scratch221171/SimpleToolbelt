package net.scratch221171.simpletoolbelt.network;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.network.STPayload;
import net.scratch221171.simpletoolbelt.common.network.STPayloads;

public final class FabricNetwork {
    private FabricNetwork() {}

    public static ResourceLocation channelOf(Class<? extends STPayload> type) {
        return STUtils.id(type.getSimpleName().toLowerCase(Locale.ROOT));
    }

    public static FriendlyByteBuf encode(STPayload payload) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        payload.write(buffer);
        return buffer;
    }

    public static void registerServerReceivers() {
        STPayloads.registerAll(new STPayloads.Registrar() {
            @Override
            public <T extends STPayload> void toServer(
                    Class<T> type, Function<FriendlyByteBuf, T> reader, BiConsumer<T, ServerPlayer> handler) {
                ServerPlayNetworking.registerGlobalReceiver(
                        channelOf(type), (server, player, listener, buffer, responseSender) -> {
                            T payload = reader.apply(buffer);
                            server.execute(() -> {
                                // 切断後はプレイヤーが保存済みで、アイテムを渡すと失われる
                                if (listener.isAcceptingMessages()) handler.accept(payload, player);
                            });
                        });
            }

            @Override
            public <T extends STPayload> void toClient(
                    Class<T> type, Function<FriendlyByteBuf, T> reader, BiConsumer<T, Player> handler) {}
        });
    }
}
