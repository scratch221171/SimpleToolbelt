package net.scratch221171.simpletoolbelt.client;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.network.OpenBeltMenuInCreativePayload;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;

public final class ClientBeltActions {
    private ClientBeltActions() {}

    /** この画面では、カーソルのアイテムをクライアントだけが管理している */
    public static boolean isCreativeInventoryOpen() {
        return Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen;
    }

    public static void requestOpenInCreative(Slot slot) {
        if (isCreativeInventoryOpen()) {
            // クリエインベントリで初期化前に開かれないように
            UUID beltId = slot.getItem().get(STDataComponents.BELT_ID.get());
            if (beltId != null) {
                STClientPlatform.INSTANCE.sendToServer(new OpenBeltMenuInCreativePayload(beltId));
            } else {
                // 謝罪
                Optional.ofNullable(Minecraft.getInstance().player)
                        .ifPresent(player -> player.displayClientMessage(
                                Component.translatable(Const.LangKey.Item.INITIALIZING_UUID), true));
            }
        }
    }
}
