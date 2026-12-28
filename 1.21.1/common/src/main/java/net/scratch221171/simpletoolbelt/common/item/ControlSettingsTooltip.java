package net.scratch221171.simpletoolbelt.common.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.STKeyMappings;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudEntries;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

final class ControlSettingsTooltip {
    private ControlSettingsTooltip() {}

    static List<Component> lines() {
        boolean isScrollAccessEnabled = ClientConfig.Behaviour.isScrollAccessEnabled();
        List<Component> lines = new ArrayList<>();
        lines.add(line(Const.LangKey.Item.FORCED_HOTBAR_SLOT, fixedHotbarSlot()));
        lines.add(line(Const.LangKey.Item.SCROLL_ACCESS, onOrOff(isScrollAccessEnabled)));
        if (isScrollAccessEnabled && ToolbeltHudEntries.needsHotkeyForScrollAccess()) {
            lines.add(Component.translatable(Const.LangKey.Item.SCROLL_ACCESS_NEEDS_HOTKEY)
                    .withStyle(ChatFormatting.YELLOW));
        }
        lines.add(line(Const.LangKey.Item.ALREADY_TAKEN_OUT, alreadyTakenOutAction()));
        lines.add(line(Const.LangKey.Item.RETURN_TO_PREVIOUS, returnToPreviousKey()));
        return lines;
    }

    private static Component line(String key, Component value) {
        return Component.translatable(key, value).withStyle(ChatFormatting.GRAY);
    }

    private static Component fixedHotbarSlot() {
        int slot = ClientConfig.Behaviour.fixedHotbarSlot();
        return slot > 0 ? highlighted(Component.literal(String.valueOf(slot))) : onOrOff(false);
    }

    private static Component alreadyTakenOutAction() {
        return highlighted(Component.translatable(
                switch (ClientConfig.Behaviour.RadialMenu.ALREADY_TAKEN_OUT.get()) {
                    case DO_NOTHING -> Const.LangKey.Item.ALREADY_TAKEN_OUT_DO_NOTHING;
                    case FIND_AND_STOW -> Const.LangKey.Item.ALREADY_TAKEN_OUT_STOW;
                    case FIND_AND_EQUIP -> Const.LangKey.Item.ALREADY_TAKEN_OUT_EQUIP;
                }));
    }

    private static Component returnToPreviousKey() {
        KeyMapping mapping = STKeyMappings.RETURN_TO_PREVIOUS;
        return highlighted(
                mapping.isUnbound()
                        ? Component.translatable(Const.LangKey.Item.KEY_UNASSIGNED)
                        : mapping.getTranslatedKeyMessage().copy());
    }

    private static Component highlighted(MutableComponent value) {
        return value.withStyle(ChatFormatting.GOLD);
    }

    private static Component onOrOff(boolean on) {
        return on
                ? Component.literal("ON").withStyle(ChatFormatting.GREEN)
                : Component.literal("OFF").withStyle(ChatFormatting.RED);
    }
}
