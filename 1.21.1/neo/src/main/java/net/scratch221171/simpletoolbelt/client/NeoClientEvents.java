package net.scratch221171.simpletoolbelt.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.hud.HotbarScrollHandler;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyDispatcher;

@EventBusSubscriber(modid = Const.MOD_ID, value = Dist.CLIENT)
public class NeoClientEvents {

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        STKeyMappings.ALL.forEach(event::register);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        STClientEvents.onClientTick();
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        ToolbeltKeyDispatcher.onKey(event.getKey(), event.getScanCode(), event.getAction());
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
        STClientEvents.insertBeltContentsTooltip(event.getItemStack(), event.getTooltipElements());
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
