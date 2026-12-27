package net.scratch221171.simpletoolbelt.common.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STItems {
    public static final Supplier<ToolbeltItem> TOOLBELT =
            register(Const.ID.Item.TOOLBELT, () -> STPlatform.INSTANCE.createToolbeltItem(new Item.Properties()));

    public static final Supplier<ToolbeltItem> NETHERITE_TOOLBELT = register(
            Const.ID.Item.NETHERITE_TOOLBELT,
            () -> STPlatform.INSTANCE.createToolbeltItem(new Item.Properties().fireResistant()));

    public static final Supplier<MenuOpenerItem> MENU_OPENER =
            register(Const.ID.Item.MENU_OPENER, () -> new MenuOpenerItem(new Item.Properties()));

    private static <T extends Item> Supplier<T> register(String name, Supplier<T> factory) {
        return STPlatform.INSTANCE.register(BuiltInRegistries.ITEM, name, factory);
    }

    static void init() {}
}
