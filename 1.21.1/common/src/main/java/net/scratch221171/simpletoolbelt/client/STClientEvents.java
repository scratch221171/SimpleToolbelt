package net.scratch221171.simpletoolbelt.client;

import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.gui.ToolbeltRadialMenuScreen;
import net.scratch221171.simpletoolbelt.client.hud.HotbarScrollHandler;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudEntries;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyMap;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;
import net.scratch221171.simpletoolbelt.client.network.ClientSettingsSync;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.client.tooltip.ToolbeltTooltip;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.ToggleAutoSwitchPayload;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.config.ClientConfig;
import net.scratch221171.simpletoolbelt.config.ServerConfig;
import net.scratch221171.simpletoolbelt.config.VersionedClientConfig;

public class STClientEvents {

    public static void onClientTick() {
        HotbarScrollHandler.onClientTick();
        Minecraft mc = Minecraft.getInstance();

        if (mc.screen == null && mc.player != null) {
            boolean clicked = false;
            while (STKeyMappings.OPEN_RADIAL_MENU.consumeClick()) clicked = true;
            // 既にキーが離されていると、閉じる契機がなく開いたままになる
            if (clicked && STKeyMappings.OPEN_RADIAL_MENU.isDown()) {
                if (allows(mc.player.getMainHandItem())) {
                    STUtils.findAnyBelt(mc.player)
                            .map(belt -> belt.get(STDataComponents.BELT_ID.get()))
                            .ifPresent(id -> mc.setScreen(new ToolbeltRadialMenuScreen(id)));
                }
            }
            if (STKeyMappings.TOGGLE_AUTO_SWITCH.consumeClick()) {
                if (ServerConfig.Item.ALLOW_AUTO_SWITCH.getAsBoolean()) {
                    STClientPlatform.INSTANCE.sendToServer(new ToggleAutoSwitchPayload());
                }
            }
        }
    }

    private static boolean allows(ItemStack held) {
        if (held.isEmpty())
            return ClientConfig.Behaviour.RadialMenu.RadialMenuOpenCondition.ALLOW_EMPTY_HAND.getAsBoolean();
        List<String> entries =
                VersionedClientConfig.Behaviour.RadialMenu.RadialMenuOpenCondition.HELD_ITEM_WHITELIST.get();
        if (entries.isEmpty()) {
            return true;
        } else {
            return STUtils.anyMatch(held, entries);
        }
    }

    public static void insertBeltContentsTooltip(
            ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements) {
        if (stack.isEmpty() && Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen) {
            Slot slot = STClientPlatform.INSTANCE.getHoveredSlot(screen);
            if (slot != null) stack = slot.getItem();
        }

        final ItemStack beltStack = stack;
        if (stack.getItem() instanceof ToolbeltItem && Screen.hasShiftDown()) {
            ClientBeltCache.read(stack).ifPresent(contents -> {
                if (contents.isEmpty()) return;
                int index = -1;
                for (int i = 0; i < elements.size(); i++) {
                    if (elements.get(i).left().orElse(null) instanceof Component component
                            && component.getContents() instanceof TranslatableContents translatable
                            && translatable.getKey().equals(Const.LangKey.Item.SHIFT_FOR_MORE_INFO)) {
                        index = i;
                        break;
                    }
                }
                if (index < 0) return;
                elements.add(index + 1, Either.right(new ToolbeltTooltip(contents, beltStack)));
            });
        }
    }

    public static void onLogout() {
        ClientBeltCache.clear();
        ToolbeltHudEntries.forgetLastScrolled();
        ToolbeltKeyMap.unload();
    }

    public static void onLogin() {
        ToolbeltKeyMap.unload();
        ClientSettingsSync.sendToServer();
    }
}
