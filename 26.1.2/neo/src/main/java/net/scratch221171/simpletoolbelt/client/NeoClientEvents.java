package net.scratch221171.simpletoolbelt.client;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.hud.HotbarScrollHandler;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyDispatcher;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = Const.MOD_ID, value = Dist.CLIENT)
public class NeoClientEvents {

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(STKeyMappings.CATEGORY);
        STKeyMappings.ALL.forEach(event::register);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        STClientEvents.onClientTick();
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide()) MiningTracker.onStartMining();
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        ToolbeltKeyDispatcher.onKey(event.getKeyEvent(), event.getAction());
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        ToolbeltKeyDispatcher.onMouseButton(event.getButton(), event.getAction());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (HotbarScrollHandler.scroll(event.getScrollDeltaX(), event.getScrollDeltaY())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() && Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen) {
            Slot slot = screen.getHoveredSlot();
            if (slot != null) stack = slot.getItem();
        }

        STClientEvents.createBeltContentsTooltip(stack).ifPresent(contents -> {
            var elements = event.getTooltipElements();
            for (int i = 0; i < elements.size(); i++) {
                if (isShiftHint(elements.get(i).left().orElse(null))) {
                    elements.add(i + 1, Either.right(contents));
                    return;
                }
            }
        });
    }

    private static boolean isShiftHint(@Nullable FormattedText line) {
        return line instanceof Component component
                && component.getContents() instanceof TranslatableContents translatable
                && translatable.getKey().equals(Const.LangKey.Item.SHIFT_FOR_MORE_INFO);
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        STClientEvents.onLogin();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        STClientEvents.onLogout();
    }
}
