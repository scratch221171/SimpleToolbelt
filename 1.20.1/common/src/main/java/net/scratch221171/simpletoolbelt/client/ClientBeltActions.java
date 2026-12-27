package net.scratch221171.simpletoolbelt.client;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.item.STItemData;
import net.scratch221171.simpletoolbelt.common.network.OpenBeltMenuInCreativePayload;

public final class ClientBeltActions {
    private ClientBeltActions() {}

    public static void requestOpenInCreative(Slot slot) {
        if (Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen) {
            // クリエインベントリで初期化前に開かれないように
            if (STItemData.getBeltId(slot.getItem()).isPresent()) {
                STClientPlatform.INSTANCE.sendToServer(new OpenBeltMenuInCreativePayload(slot.getContainerSlot()));
            } else {
                // 謝罪
                Optional.ofNullable(Minecraft.getInstance().player)
                        .ifPresent(player -> player.displayClientMessage(
                                Component.translatable(Const.LangKey.Item.INITIALIZING_UUID), true));
            }
        }
    }
}
