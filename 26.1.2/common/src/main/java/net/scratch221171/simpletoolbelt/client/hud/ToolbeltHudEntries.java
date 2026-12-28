package net.scratch221171.simpletoolbelt.client.hud;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyMap;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyMap.SlotRef;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.config.ClientConfig;
import org.jspecify.annotations.Nullable;

public final class ToolbeltHudEntries {
    public record Entry(InputConstants.Key key, SlotRef ref, ItemStack initial, ItemStack current) {
        private boolean isHeldBy(Player player) {
            return !initial.isEmpty() && current.isEmpty() && STUtils.isSameItem(initial, player.getMainHandItem());
        }

        boolean canScrollTo(Player player) {
            return !opensScreenWhenSelected() && (!current.isEmpty() || isInInventory(player));
        }

        private boolean opensScreenWhenSelected() {
            return (current.isEmpty() ? initial : current).getItem() instanceof MenuOpenerItem;
        }

        private boolean isInInventory(Player player) {
            if (initial.isEmpty()) return false;
            Inventory inv = player.getInventory();
            for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
                if (STUtils.isSameItem(initial, inv.getItem(i))) return true;
            }
            return false;
        }
    }

    private static final long SERVER_RESPONSE_GRACE_MILLIS = 1000;

    @Nullable private static SlotRef lastScrolled = null;

    private static long lastScrolledAt = 0;

    private ToolbeltHudEntries() {}

    public static List<Entry> listHotkeySlotsInBeltOrder(Player player) {
        return hotkeysOfCarriedBelts(player)
                .sorted(Comparator.comparing((Map.Entry<InputConstants.Key, SlotRef> e) ->
                                e.getValue().beltId())
                        .thenComparingInt(e -> e.getValue().slot()))
                .flatMap(e -> toEntry(e.getKey(), e.getValue()).stream())
                .limit(ClientConfig.Appearance.Hud.LENGTH.getAsInt())
                .toList();
    }

    private static Stream<Map.Entry<InputConstants.Key, SlotRef>> hotkeysOfCarriedBelts(Player player) {
        return ToolbeltKeyMap.entries().stream()
                .filter(e -> e.getValue().slot() != SelectBeltSlotPayload.STOW_INDEX)
                .filter(e -> STUtils.findBelt(player, e.getValue().beltId()).isPresent());
    }

    public static boolean needsHotkeyForScrollAccess() {
        Player player = Minecraft.getInstance().player;
        return player != null
                && ClientConfig.Behaviour.isScrollAccessEnabled()
                && STUtils.findAnyBeltWithCondition(player, belt -> true).isPresent()
                && hotkeysOfCarriedBelts(player).findAny().isEmpty();
    }

    private static Optional<Entry> toEntry(InputConstants.Key key, SlotRef ref) {
        return ClientBeltCache.read(ref.beltId())
                .filter(c -> ref.slot() >= 0 && ref.slot() < c.totalSize())
                .map(c -> new Entry(key, ref, c.getInitial(ref.slot()), c.getCurrent(ref.slot())));
    }

    static boolean isScrollAccessActive(List<Entry> entries, Player player) {
        return ClientConfig.Behaviour.isScrollAccessEnabled()
                && !player.isSpectator()
                && entries.stream().anyMatch(e -> e.canScrollTo(player));
    }

    public static int highlightedIndex(List<Entry> entries, Player player) {
        int fixed = fixedHotbarIndex();
        if (fixed >= 0 && player.getInventory().getSelectedSlot() != fixed) return -1;

        int last = lastScrolledIndex(entries);
        if (last >= 0 && (isAwaitingServer() || entries.get(last).isHeldBy(player))) return last;
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).isHeldBy(player)) return i;
        }
        return -1;
    }

    static int scrollOriginIndex(List<Entry> entries, Player player) {
        if (player.getInventory().getSelectedSlot() != fixedHotbarIndex()) return -1;
        int highlighted = highlightedIndex(entries, player);
        // 持ち替えに失敗しても、同じ枠で足踏みせず先へ進めるようにする
        return highlighted >= 0 ? highlighted : lastScrolledIndex(entries);
    }

    private static int lastScrolledIndex(List<Entry> entries) {
        if (lastScrolled == null) return -1;
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).ref().equals(lastScrolled)) return i;
        }
        return -1;
    }

    private static boolean isAwaitingServer() {
        return System.currentTimeMillis() - lastScrolledAt < SERVER_RESPONSE_GRACE_MILLIS;
    }

    static void setLastScrolled(SlotRef ref) {
        lastScrolled = ref;
        lastScrolledAt = System.currentTimeMillis();
    }

    public static void forgetLastScrolled() {
        lastScrolled = null;
    }

    static int fixedHotbarIndex() {
        return ClientConfig.Behaviour.fixedHotbarSlot() - 1;
    }
}
