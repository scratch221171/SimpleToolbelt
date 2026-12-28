package net.scratch221171.simpletoolbelt.common.network;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

// C2S
public record InsertInCreativePayload(UUID beltId, ItemStack stack) implements STPayload {
    private static final int MAX_ITEM_BYTES = 20_000;

    public InsertInCreativePayload(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), ItemStack.of(Objects.requireNonNull(buffer.readNbt())));
    }

    /** 約32 KBを超えるpayloadを送ると、サーバーから切断される */
    public static boolean canSend(ItemStack stack) {
        return stack.save(new CompoundTag()).sizeInBytes() <= MAX_ITEM_BYTES;
    }

    /** writeItemは、Forgeではアイテムのデータを一部省くことがある */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(beltId);
        buffer.writeNbt(stack.save(new CompoundTag()));
    }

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
}
