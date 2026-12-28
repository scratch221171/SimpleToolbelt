package net.scratch221171.simpletoolbelt.client;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.InsertInCreativePayload;
import net.scratch221171.simpletoolbelt.common.network.OpenBeltMenuInCreativePayload;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;

public final class ClientBeltActions {
    private static ItemStack awaitingInsertResult = ItemStack.EMPTY;

    private ClientBeltActions() {}

    /** この画面では、カーソルのアイテムをクライアントだけが管理している */
    private static boolean isCreativeInventoryOpen() {
        return Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen;
    }

    public static void requestOpenInCreative(Slot slot) {
        if (!isCreativeInventoryOpen()) return;
        findBeltId(slot)
                .ifPresent(beltId -> STClientPlatform.INSTANCE.sendToServer(new OpenBeltMenuInCreativePayload(beltId)));
    }

    public static void requestInsertInCreative(Slot slot, ItemStack carried) {
        if (!isCreativeInventoryOpen() || carried == awaitingInsertResult) return;
        if (carried.getItem() instanceof ToolbeltItem) return;
        findBeltId(slot).ifPresent(beltId -> {
            awaitingInsertResult = carried;
            STClientPlatform.INSTANCE.sendToServer(new InsertInCreativePayload(beltId, carried.copy()));
        });
    }

    public static void onInsertedInCreative(int count) {
        awaitingInsertResult.shrink(Math.min(count, awaitingInsertResult.getCount()));
        awaitingInsertResult = ItemStack.EMPTY;
    }

    /** クリエイティブのタブから出した直後のベルトには、まだIDがない */
    private static Optional<UUID> findBeltId(Slot slot) {
        Optional<UUID> beltId = Optional.ofNullable(slot.getItem().get(STDataComponents.BELT_ID.get()));
        if (beltId.isEmpty()) {
            // 謝罪
            Optional.ofNullable(Minecraft.getInstance().player)
                    .ifPresent(player ->
                            player.sendOverlayMessage(Component.translatable(Const.LangKey.Item.INITIALIZING_UUID)));
        }
        return beltId;
    }
}
