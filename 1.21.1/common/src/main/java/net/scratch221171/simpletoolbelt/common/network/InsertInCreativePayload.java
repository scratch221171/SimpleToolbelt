package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.platform.STPlatform;
import org.jspecify.annotations.NonNull;

// C2S
public record InsertInCreativePayload(UUID beltId, ItemStack stack) implements CustomPacketPayload {
    public static final Type<InsertInCreativePayload> TYPE =
            new Type<>(STUtils.id(Const.ID.Payload.INSERT_IN_CREATIVE));

    public static final StreamCodec<RegistryFriendlyByteBuf, InsertInCreativePayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    InsertInCreativePayload::beltId,
                    ItemStack.validatedStreamCodec(ItemStack.STREAM_CODEC),
                    InsertInCreativePayload::stack,
                    InsertInCreativePayload::new);

    public static void handle(InsertInCreativePayload payload, ServerPlayer player) {
        STPlatform.INSTANCE.sendToPlayer(player, new CreativeInsertResultPayload(payload.insert(player)));
    }

    private int insert(ServerPlayer player) {
        if (!player.isCreative()
                || stack.getCount() > stack.getMaxStackSize()
                || !stack.isItemEnabled(player.level().enabledFeatures())) return 0;
        return STUtils.findBelt(player, beltId)
                .map(belt -> ToolbeltItem.insertIntoBelt(player, belt, stack))
                .orElse(0);
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
