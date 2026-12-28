package net.scratch221171.simpletoolbelt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Const {

    public static final String MOD_ID = "simpletoolbelt";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String INITIALIZING = "Initializing {}";

    public static final class ID {

        public static final class Item {

            public static final String TOOLBELT = "toolbelt";
            public static final String NETHERITE_TOOLBELT = "netherite_toolbelt";
            public static final String MENU_OPENER = "menu_opener";
        }

        public static final class DataComponent {

            public static final String BELT_ID = "belt_id";
            public static final String EXTRA_PAGES = "extra_pages";
            public static final String WRAPPED_ITEM = "wrapped_item";
        }

        public static final class Enchantments {

            public static final String HANDY = "handy";
        }

        public static final class Menu {

            public static final String TOOLBELT = "toolbelt";
        }

        public static final class Payload {

            public static final String SELECT_BELT_SLOT = "select_belt_slot";
            public static final String SCROLL_TO_BELT_SLOT = "scroll_to_belt_slot";
            public static final String STOW_FORCED_HOTBAR_SLOT = "stow_forced_hotbar_slot";
            public static final String PLACE_BELT_SLOT = "place_belt_slot";
            public static final String PICK_FROM_BELT = "pick_from_belt";
            public static final String FINISH_MINING = "finish_mining";
            public static final String RETURN_TO_PREVIOUS = "return_to_previous";
            public static final String REQUEST_BELT_CONTENTS = "request_belt_contents";
            public static final String OPEN_BELT_MENU_IN_CREATIVE = "open_belt_menu_in_creative";
            public static final String INSERT_IN_CREATIVE = "insert_in_creative";
            public static final String CREATIVE_INSERT_RESULT = "creative_insert_result";
            public static final String SYNC_BELT_CONTENTS = "sync_belt_contents";
            public static final String TOGGLE_AUTO_SWITCH = "toggle_auto_switch";
            public static final String AUTO_SWITCH_SETTINGS = "auto_switch_settings";
            public static final String FORCED_HOTBAR_SLOT_SETTINGS = "forced_hotbar_slot_settings";
            public static final String ALREADY_TAKEN_OUT_SETTINGS = "already_taken_out_settings";
        }

        public static final class Recipe {
            public static final String TOOLBELT_PAGE_UPGRADE = "toolbelt_page_upgrade";
            public static final String NETHERITE_TOOLBELT_CLONE = "netherite_toolbelt_clone";
        }

        public static final class Attachment {
            public static final String AUTO_TOOL_SWITCH = "auto_tool_switch";
        }
    }

    public static final class LangKey {

        public static String MOD_MENU = "modmenu.descriptionTranslation." + MOD_ID;

        public static final class Item {
            public static final String PREFIX = "item";

            public static final String INITIALIZING_UUID = define(PREFIX, ID.Item.TOOLBELT + "InitializingUUID");
            public static final String SHIFT_FOR_MORE_INFO = define(PREFIX, ID.Item.TOOLBELT + "ShiftKey");
            public static final String TOOLBELT_HINT = define(PREFIX, ID.Item.TOOLBELT + "Hint");
            public static final String INSERT_HINT = define(PREFIX, ID.Item.TOOLBELT + "InsertHint");
            public static final String EXTRA_PAGE = define(PREFIX, ID.Item.TOOLBELT + "ExtraPage");
            public static final String ENERGY = define(PREFIX, ID.Item.TOOLBELT + "Energy");
            public static final String FORCED_HOTBAR_SLOT = define(PREFIX, ID.Item.TOOLBELT + "ForcedHotbarSlot");
            public static final String SCROLL_ACCESS = define(PREFIX, ID.Item.TOOLBELT + "ScrollAccess");
            public static final String SCROLL_ACCESS_NEEDS_HOTKEY =
                    define(PREFIX, ID.Item.TOOLBELT + "ScrollAccess.needsHotkey");
            public static final String ALREADY_TAKEN_OUT = define(PREFIX, ID.Item.TOOLBELT + "AlreadyTakenOut");
            public static final String ALREADY_TAKEN_OUT_DO_NOTHING =
                    define(PREFIX, ID.Item.TOOLBELT + "AlreadyTakenOut.doNothing");
            public static final String ALREADY_TAKEN_OUT_STOW =
                    define(PREFIX, ID.Item.TOOLBELT + "AlreadyTakenOut.stow");
            public static final String ALREADY_TAKEN_OUT_EQUIP =
                    define(PREFIX, ID.Item.TOOLBELT + "AlreadyTakenOut.equip");
            public static final String RETURN_TO_PREVIOUS = define(PREFIX, ID.Item.TOOLBELT + "ReturnToPrevious");
            public static final String KEY_UNASSIGNED = define(PREFIX, ID.Item.TOOLBELT + "KeyUnassigned");
            public static final String TOGGLE_AUTO_SWITCH = define(PREFIX, ID.Item.TOOLBELT + "ToggleAutoSwitch");
            public static final String INVENTORY_FULL = define(PREFIX, ID.Item.TOOLBELT + "InventoryFull");
            public static final String AUTO_SWITCH_FAILED = define(PREFIX, ID.Item.TOOLBELT + "AutoSwitchFailed");
            public static final String MENU_OPENER_HINT = define(PREFIX, ID.Item.MENU_OPENER + "Hint");
            public static final String EMPTY = define(PREFIX, ID.Item.MENU_OPENER + "Empty");
            public static final String CONTAINS = define(PREFIX, ID.Item.MENU_OPENER + "Contains");
        }

        public static final class Enchantment {
            public static final String PREFIX = "enchantment";

            public static final String HANDY = define(PREFIX, ID.Enchantments.HANDY);
        }

        public static final class Screen {
            public static final String PREFIX = "gui";

            public static final String TOOLBELT_SCREEN_TITLE = define(PREFIX, "toolbelt.title");
            public static final String RADIAL_MENU_SCREEN_TITLE = define(PREFIX, "radialMenu.title");
            public static final String RADIAL_MENU_TOOLTIP_STOW_ALL = define(PREFIX, "radialMenu.tooltip.stowAll");
            public static final String RADIAL_MENU_TOOLTIP_STOW = define(PREFIX, "radialMenu.tooltip.stow");
            public static final String RADIAL_MENU_RELEASE_TO_SELECT = define(PREFIX, "radialMenu.releaseToSelect");
            public static final String RADIAL_MENU_PLACE_IN_OFFHAND = define(PREFIX, "radialMenu.placeInOffhand");
            public static final String RADIAL_MENU_PLACE_IN_HOTBAR = define(PREFIX, "radialMenu.placeInHotbar");
            public static final String RADIAL_MENU_PAGE_INDEX = define(PREFIX, "radialMenu.pageIndex");
            public static final String HUD_NO_HOTKEYS = define(PREFIX, "hud.noHotkeys");
            public static final String KEYMAP_OPEN = define(PREFIX, "keymap.open");
            public static final String KEYMAP_TITLE = define(PREFIX, "keymap.title");
            public static final String KEYMAP_ASSIGN = define(PREFIX, "keymap.assign");
            public static final String KEYMAP_CLEAR = define(PREFIX, "keymap.clear");
            public static final String KEYMAP_PRESS_KEY = define(PREFIX, "keymap.pressKey");
        }

        public static final class Command {
            public static final String PREFIX = "commands";

            public static final String NOT_FOUND = define(PREFIX, "list.failed.notfound");
            public static final String PRINT_ALL = define(PREFIX, "list.success.printall");
            public static final String RESTORED = define(PREFIX, "restore.success.restored");
        }

        public static final class Key {
            public static final String PREFIX = "key";

            public static final String CATEGORY = define(PREFIX, "category");
            public static final String RADIAL_MENU = define(PREFIX, "radialMenu");
            public static final String TOGGLE_AUTO_SWITCH = define(PREFIX, "toggleAutoSwitch");
            public static final String RETURN_TO_PREVIOUS = define(PREFIX, "returnToPrevious");
        }

        private static String define(String prefix, String key) {
            return prefix + "." + MOD_ID + "." + key;
        }
    }
}
