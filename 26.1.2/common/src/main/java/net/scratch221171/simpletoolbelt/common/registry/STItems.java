package net.scratch221171.simpletoolbelt.common.registry;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STItems {
    public static final Supplier<ToolbeltItem> TOOLBELT =
            register(Const.ID.Item.TOOLBELT, STPlatform.INSTANCE::createToolbeltItem);

    public static final Supplier<ToolbeltItem> NETHERITE_TOOLBELT = register(
            Const.ID.Item.NETHERITE_TOOLBELT,
            properties -> STPlatform.INSTANCE.createToolbeltItem(properties.fireResistant()));

    public static final Supplier<MenuOpenerItem> MENU_OPENER = register(Const.ID.Item.MENU_OPENER, MenuOpenerItem::new);

    private static <T extends Item> Supplier<T> register(String name, Function<Item.Properties, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, STUtils.id(name));
        return STPlatform.INSTANCE.register(
                BuiltInRegistries.ITEM, name, () -> factory.apply(new Item.Properties().setId(key)));
    }

    static void init() {}
}
