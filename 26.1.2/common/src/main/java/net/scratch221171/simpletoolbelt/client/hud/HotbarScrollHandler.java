package net.scratch221171.simpletoolbelt.client.hud;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.network.ScrollToBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.network.StowForcedHotbarSlotPayload;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

public final class HotbarScrollHandler {
    private static boolean wasFixedSlotSelected = false;

    public static boolean scroll(double deltaX, double deltaY) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null || player.isSpectator()) return false;
        double delta = deltaY != 0 ? deltaY : -deltaX;
        if (delta == 0) return false;

        List<ToolbeltHudEntries.Entry> entries = ToolbeltHudEntries.listHotkeySlotsInBeltOrder(player);
        if (!ToolbeltHudEntries.isScrollAccessActive(entries, player)) return false;

        Inventory inv = player.getInventory();
        int fixed = ToolbeltHudEntries.fixedHotbarIndex();
        int hudSize = entries.size();
        int ringSize = hudSize + Inventory.getSelectionSize();
        int origin = ToolbeltHudEntries.scrollOriginIndex(entries, player);
        int pos = origin >= 0 ? origin : hudSize + inv.getSelectedSlot();
        int step = delta > 0 ? -1 : 1;
        do {
            pos = Math.floorMod(pos + step, ringSize);
        } while (pos < hudSize ? !entries.get(pos).canScrollTo(player) : pos - hudSize == fixed);

        if (pos >= hudSize) {
            inv.setSelectedSlot(pos - hudSize);
            ToolbeltHudEntries.forgetLastScrolled();
            return true;
        }

        wasFixedSlotSelected = true;
        // サーバー側で選択枠を変えると、返事を待つ間に進んだスクロールが巻き戻る。先にこちらで選んで伝える
        inv.setSelectedSlot(fixed);
        STClientPlatform.INSTANCE.sendSelectedHotbarSlotToServer();
        var ref = entries.get(pos).ref();
        ToolbeltHudEntries.setLastScrolled(ref);
        STClientPlatform.INSTANCE.sendToServer(new ScrollToBeltSlotPayload(ref.beltId(), ref.slot()));
        return true;
    }

    public static void onClientTick() {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean isFixedSlotSelected =
                player != null && player.getInventory().getSelectedSlot() == ToolbeltHudEntries.fixedHotbarIndex();
        if (!isFixedSlotSelected) ToolbeltHudEntries.forgetLastScrolled();
        if (player != null && wasFixedSlotSelected && !isFixedSlotSelected) returnFixedSlotToolToBelt(player);
        wasFixedSlotSelected = isFixedSlotSelected;
    }

    private static void returnFixedSlotToolToBelt(LocalPlayer player) {
        if (!ClientConfig.Behaviour.isScrollAccessEnabled() || player.isSpectator()) return;
        ToolbeltHudEntries.listHotkeySlotsInBeltOrder(player).stream()
                .map(entry -> entry.ref().beltId())
                .distinct()
                .forEach(beltId -> STClientPlatform.INSTANCE.sendToServer(new StowForcedHotbarSlotPayload(beltId)));
    }
}
