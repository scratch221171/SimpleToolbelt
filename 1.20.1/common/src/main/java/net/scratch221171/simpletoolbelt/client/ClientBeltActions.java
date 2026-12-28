package net.scratch221171.simpletoolbelt.client;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.STItemData;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.InsertInCreativePayload;
import net.scratch221171.simpletoolbelt.common.network.OpenBeltMenuInCreativePayload;
import net.scratch221171.simpletoolbelt.common.network.PickFromBeltPayload;

public final class ClientBeltActions {
    private static ItemStack awaitingInsertResult = ItemStack.EMPTY;

    private ClientBeltActions() {}

    /** この画面では、カーソルのアイテムをクライアントだけが管理している */
    private static boolean isCreativeInventoryOpen() {
        return Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen;
    }

    /** 枠の番号はキャッシュが古いとずれるので、アイテムを送ってサーバーに探させる */
    public static void pickIfOnlyInBelt(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || player.getAbilities().instabuild) return;
        if (player.getInventory().findSlotMatchingItem(stack) >= 0) return;
        if (STUtils.findAnyBeltWithCondition(player, belt -> mayContain(belt, stack))
                .isEmpty()) return;
        STClientPlatform.INSTANCE.sendToServer(new PickFromBeltPayload(stack));
    }

    private static boolean mayContain(ItemStack belt, ItemStack stack) {
        return ClientBeltCache.read(belt)
                .map(contents -> contents.findCurrent(stack) >= 0)
                .orElse(true);
    }

    public static void requestOpenInCreative(Slot slot) {
        if (!isCreativeInventoryOpen()) return;
        findBeltId(slot)
                .ifPresent(beltId -> STClientPlatform.INSTANCE.sendToServer(new OpenBeltMenuInCreativePayload(beltId)));
    }

    public static void requestInsertInCreative(Slot slot, ItemStack carried) {
        if (!isCreativeInventoryOpen() || carried == awaitingInsertResult) return;
        if (carried.getItem() instanceof ToolbeltItem || !InsertInCreativePayload.canSend(carried)) return;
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
        Optional<UUID> beltId = STItemData.getBeltId(slot.getItem());
        if (beltId.isEmpty()) {
            // 謝罪
            Optional.ofNullable(Minecraft.getInstance().player)
                    .ifPresent(player -> player.displayClientMessage(
                            Component.translatable(Const.LangKey.Item.INITIALIZING_UUID), true));
        }
        return beltId;
    }
}
