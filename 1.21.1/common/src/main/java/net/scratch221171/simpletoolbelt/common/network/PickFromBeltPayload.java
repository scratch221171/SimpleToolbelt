package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.jspecify.annotations.NonNull;

// C2S
public record PickFromBeltPayload(ItemStack stack) implements CustomPacketPayload {

    public static final Type<PickFromBeltPayload> TYPE = new Type<>(STUtils.id(Const.ID.Payload.PICK_FROM_BELT));

    public static final StreamCodec<RegistryFriendlyByteBuf, PickFromBeltPayload> STREAM_CODEC =
            StreamCodec.composite(ItemStack.STREAM_CODEC, PickFromBeltPayload::stack, PickFromBeltPayload::new);

    public static void handle(PickFromBeltPayload payload, ServerPlayer player) {
        ToolbeltItem.pickFromBelt(player, payload.stack());
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
