package net.scratch221171.simpletoolbelt.network;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.scratch221171.simpletoolbelt.client.SimpleToolbeltClient;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.network.STPayload;
import net.scratch221171.simpletoolbelt.common.network.STPayloads;

public final class ForgeNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            STUtils.id("main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    private ForgeNetwork() {}

    public static void register() {
        STPayloads.registerAll(new STPayloads.Registrar() {
            private int nextId = 0;

            @Override
            public <T extends STPayload> void toServer(
                    Class<T> type, Function<FriendlyByteBuf, T> reader, BiConsumer<T, ServerPlayer> handler) {
                register(type, reader, NetworkDirection.PLAY_TO_SERVER, (payload, context) -> {
                    if (context.getSender() != null) STPayloads.handleOnServer(payload, context.getSender(), handler);
                });
            }

            @Override
            public <T extends STPayload> void toClient(
                    Class<T> type, Function<FriendlyByteBuf, T> reader, BiConsumer<T, Player> handler) {
                register(type, reader, NetworkDirection.PLAY_TO_CLIENT, (payload, context) -> {
                    Player player = SimpleToolbeltClient.getPlayer();
                    if (player != null) handler.accept(payload, player);
                });
            }

            private <T extends STPayload> void register(
                    Class<T> type,
                    Function<FriendlyByteBuf, T> reader,
                    NetworkDirection direction,
                    BiConsumer<T, NetworkEvent.Context> handler) {
                CHANNEL.registerMessage(
                        nextId++,
                        type,
                        STPayload::write,
                        reader,
                        (payload, contextSupplier) -> handleOnMainThread(payload, contextSupplier, handler),
                        Optional.of(direction));
            }
        });
    }

    private static <T> void handleOnMainThread(
            T payload, Supplier<NetworkEvent.Context> contextSupplier, BiConsumer<T, NetworkEvent.Context> handler) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> handler.accept(payload, context));
        context.setPacketHandled(true);
    }
}
