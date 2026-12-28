package net.scratch221171.simpletoolbelt.client.keymap;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

/** ラジアルメニューから道具を配置するキー。バニラの入れ替え操作と同じキーを使う */
public final class PlacementKeys {
    private PlacementKeys() {}

    /** @return 道具を出すインベントリのスロット。配置のキーでないか、ホットキーに使われていれば空 */
    public static OptionalInt targetSlot(InputConstants.Key key) {
        if (ToolbeltKeyMap.get(key).isPresent()) return OptionalInt.empty();
        Options options = Minecraft.getInstance().options;
        if (isBoundTo(options.keySwapOffhand, key)) return OptionalInt.of(Inventory.SLOT_OFFHAND);
        if (ClientConfig.Behaviour.isScrollAccessEnabled()) return OptionalInt.empty();
        return IntStream.range(0, options.keyHotbarSlots.length)
                .filter(slot -> isBoundTo(options.keyHotbarSlots[slot], key))
                .findFirst();
    }

    private static boolean isBoundTo(KeyMapping mapping, InputConstants.Key key) {
        return !mapping.isUnbound() && mapping.saveString().equals(key.getName());
    }

    public static List<Component> hints() {
        Options options = Minecraft.getInstance().options;
        List<Component> hints = new ArrayList<>();
        if (!options.keySwapOffhand.isUnbound()) {
            hints.add(Component.translatable(
                    Const.LangKey.Screen.RADIAL_MENU_PLACE_IN_OFFHAND,
                    options.keySwapOffhand.getTranslatedKeyMessage()));
        }
        if (!ClientConfig.Behaviour.isScrollAccessEnabled()
                && Stream.of(options.keyHotbarSlots).allMatch(KeyMapping::isDefault)) {
            hints.add(Component.translatable(Const.LangKey.Screen.RADIAL_MENU_PLACE_IN_HOTBAR));
        }
        return hints;
    }
}
