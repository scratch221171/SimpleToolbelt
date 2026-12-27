package net.scratch221171.simpletoolbelt.client.hud;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.network.ScrollToBeltSlotPayload;
import net.scratch221171.simpletoolbelt.mixin.MultiPlayerGameModeInvoker;

@EventBusSubscriber(modid = Const.MOD_ID, value = Dist.CLIENT)
public final class HotbarScrollHandler {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || mc.screen != null || player.isSpectator()) return;
        double delta = event.getScrollDeltaY() != 0 ? event.getScrollDeltaY() : -event.getScrollDeltaX();
        if (delta == 0) return;

        List<ToolbeltHudEntries.Entry> entries = ToolbeltHudEntries.listHotkeySlotsInBeltOrder(player);
        if (!ToolbeltHudEntries.isScrollAccessActive(entries, player)) return;
        event.setCanceled(true);

        Inventory inv = player.getInventory();
        int fixed = ToolbeltHudEntries.fixedHotbarIndex();
        int hudSize = entries.size();
        int ringSize = hudSize + Inventory.getSelectionSize();
        int origin = ToolbeltHudEntries.scrollOriginIndex(entries, player);
        int pos = origin >= 0 ? origin : hudSize + inv.selected;
        int step = delta > 0 ? -1 : 1;
        do {
            pos = Math.floorMod(pos + step, ringSize);
        } while (pos < hudSize ? !entries.get(pos).canScrollTo(player) : pos - hudSize == fixed);

        if (pos >= hudSize) {
            inv.selected = pos - hudSize;
            ToolbeltHudEntries.forgetLastScrolled();
            return;
        }

        // サーバー側で選択枠を変えると、返事を待つ間に進んだスクロールが巻き戻る。先にこちらで選んで伝える
        inv.selected = fixed;
        ((MultiPlayerGameModeInvoker) mc.gameMode).simpletoolbelt$ensureHasSentCarriedItem();
        var ref = entries.get(pos).ref();
        ToolbeltHudEntries.setLastScrolled(ref);
        PacketDistributor.sendToServer(new ScrollToBeltSlotPayload(ref.beltId(), ref.slot()));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.getInventory().selected != ToolbeltHudEntries.fixedHotbarIndex()) {
            ToolbeltHudEntries.forgetLastScrolled();
        }
    }
}
