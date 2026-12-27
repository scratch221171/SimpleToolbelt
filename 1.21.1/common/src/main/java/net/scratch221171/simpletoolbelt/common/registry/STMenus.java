package net.scratch221171.simpletoolbelt.common.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.menu.ToolbeltMenu;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STMenus {
    public static final Supplier<MenuType<ToolbeltMenu>> TOOLBELT = STPlatform.INSTANCE.register(
            BuiltInRegistries.MENU,
            Const.ID.Menu.TOOLBELT,
            () -> STPlatform.INSTANCE.createMenuType(ToolbeltMenu::new, ToolbeltMenu.OpenData.STREAM_CODEC));

    static void init() {}
}
