package net.scratch221171.simpletoolbelt.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

final class ControlSettingsTooltip {
    private ControlSettingsTooltip() {}

    static List<Component> lines() {
        return List.of(
                line(Const.LangKey.Item.FORCED_HOTBAR_SLOT, forcedHotbarSlot()),
                line(Const.LangKey.Item.SCROLL_ACCESS, onOrOff(isScrollAccessUsable())),
                line(Const.LangKey.Item.ALREADY_TAKEN_OUT, alreadyTakenOutAction()));
    }

    private static Component line(String key, Component value) {
        return Component.translatable(key, value).withStyle(ChatFormatting.GRAY);
    }

    private static Component forcedHotbarSlot() {
        int slot = ClientConfig.Behaviour.RadialMenu.FORCED_HOTBAR_SLOT.getAsInt();
        return slot > 0 ? highlighted(Component.literal(String.valueOf(slot))) : onOrOff(false);
    }

    private static boolean isScrollAccessUsable() {
        return ClientConfig.Appearance.Hud.SCROLL_ACCESS.getAsBoolean()
                && ClientConfig.Appearance.Hud.ENABLED.getAsBoolean()
                && ClientConfig.Behaviour.RadialMenu.FORCED_HOTBAR_SLOT.getAsInt() > 0;
    }

    private static Component alreadyTakenOutAction() {
        return highlighted(Component.translatable(
                switch (ClientConfig.Behaviour.RadialMenu.ALREADY_TAKEN_OUT.get()) {
                    case DO_NOTHING -> Const.LangKey.Item.ALREADY_TAKEN_OUT_DO_NOTHING;
                    case FIND_AND_STOW -> Const.LangKey.Item.ALREADY_TAKEN_OUT_STOW;
                    case FIND_AND_EQUIP -> Const.LangKey.Item.ALREADY_TAKEN_OUT_EQUIP;
                }));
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
