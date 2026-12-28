package net.scratch221171.simpletoolbelt.datagen.lang;

import net.minecraft.data.PackOutput;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.STKeyMappings;
import net.scratch221171.simpletoolbelt.common.registry.STItems;

public class STEnglishLangProvider extends STLangProvider {

    public STEnglishLangProvider(PackOutput output) {
        super(output, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(Const.LangKey.MOD_MENU, "Adds a simple tool belt.");

        // アイテム
        addItem(STItems.TOOLBELT, "Toolbelt");
        addItem(STItems.NETHERITE_TOOLBELT, "Netherite Toolbelt");
        add(Const.LangKey.Item.INITIALIZING_UUID, "Initializing...");
        add(Const.LangKey.Item.SHIFT_FOR_MORE_INFO, "Hold [%s] for more");
        add(Const.LangKey.Item.TOOLBELT_HINT, "Use while held, or right-click in a GUI to open the menu.");
        add(Const.LangKey.Item.INSERT_HINT, "Right-click it with an item on the cursor to put the item in.");
        add(Const.LangKey.Item.EXTRA_PAGE, "Extra Pages: %s");
        add(Const.LangKey.Item.ENERGY, "Energy: %s / %s FE");
        add(Const.LangKey.Item.FORCED_HOTBAR_SLOT, "Fixed Hotbar Slot: %s");
        add(Const.LangKey.Item.SCROLL_ACCESS, "Scroll to HUD: %s");
        add(
                Const.LangKey.Item.SCROLL_ACCESS_NEEDS_HOTKEY,
                "Assign hotkeys in the belt's screen to show tools in the HUD");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT, "Selecting a Tool Already Out: %s");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT_DO_NOTHING, "Do Nothing");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT_STOW, "Stow It");
        add(Const.LangKey.Item.ALREADY_TAKEN_OUT_EQUIP, "Equip It");
        add(Const.LangKey.Item.RETURN_TO_PREVIOUS, "Return to Previous Item: %s");
        add(Const.LangKey.Item.KEY_UNASSIGNED, "Not Assigned");
        add(Const.LangKey.Item.TOGGLE_AUTO_SWITCH, "Auto Switch: %s");
        add(Const.LangKey.Item.INVENTORY_FULL, "Inventory full!");
        add(Const.LangKey.Item.AUTO_SWITCH_FAILED, "Auto switch failed: %s");
        addItem(STItems.MENU_OPENER, "Menu Opener");
        add(Const.LangKey.Item.MENU_OPENER_HINT, "Can hold blocks with menus, such as crafting tables.");
        add(Const.LangKey.Item.EMPTY, "Empty");
        add(Const.LangKey.Item.CONTAINS, "Contains: %s");

        // エンチャント
        add(Const.LangKey.Enchantment.HANDY, "Handy");

        // スクリーン
        add(Const.LangKey.Screen.TOOLBELT_SCREEN_TITLE, "Toolbelt");
        add(Const.LangKey.Screen.RADIAL_MENU_SCREEN_TITLE, "Radial Menu");
        add(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW, "Stow This");
        add(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW_ALL, "Stow All");
        add(Const.LangKey.Screen.RADIAL_MENU_RELEASE_TO_SELECT, "Release to select");
        add(Const.LangKey.Screen.RADIAL_MENU_PLACE_IN_OFFHAND, "%s: Offhand");
        add(Const.LangKey.Screen.RADIAL_MENU_PLACE_IN_HOTBAR, "1-9: Hotbar");
        add(Const.LangKey.Screen.RADIAL_MENU_PAGE_INDEX, "Page %s / %s");
        add(Const.LangKey.Screen.HUD_NO_HOTKEYS, "No hotkeys set");
        add(Const.LangKey.Screen.KEYMAP_OPEN, "Hotkeys");
        add(Const.LangKey.Screen.KEYMAP_TITLE, "Hotkey Assignment");
        add(Const.LangKey.Screen.KEYMAP_ASSIGN, "Left-click to assign a key");
        add(Const.LangKey.Screen.KEYMAP_CLEAR, "Right-click to clear");
        add(Const.LangKey.Screen.KEYMAP_PRESS_KEY, "Press a key");

        // コマンド
        add(Const.LangKey.Command.NOT_FOUND, "Belt not found");
        add(Const.LangKey.Command.PRINT_ALL, "UUID stored in storage: %s");
        add(Const.LangKey.Command.RESTORED, "Restored the belt with the following UUID: %s");

        // キー
        add(STKeyMappings.CATEGORY.id().toLanguageKey("key.category"), "Simple Toolbelt");
        add(Const.LangKey.Key.RADIAL_MENU, "Open Radial Menu");
        add(Const.LangKey.Key.RETURN_TO_PREVIOUS, "Return to Previous Item");
        add(Const.LangKey.Key.TOGGLE_AUTO_SWITCH, "Automatic Tool Switching");
    }
}
