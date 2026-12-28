package net.scratch221171.simpletoolbelt.client;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.scratch221171.simpletoolbelt.client.gui.ToolbeltScreen;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudLayer;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;
import net.scratch221171.simpletoolbelt.client.network.ClientSettingsSync;
import net.scratch221171.simpletoolbelt.client.tooltip.ClientToolbeltTooltip;
import net.scratch221171.simpletoolbelt.client.tooltip.ToolbeltTooltip;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.energy.BeltEnergyStorage;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STMenus;
import net.scratch221171.simpletoolbelt.platform.ForgePlatform;
import org.jspecify.annotations.Nullable;

public final class SimpleToolbeltClient {
    private SimpleToolbeltClient() {}

    public static void init(IEventBus modEventBus) {
        ForgePlatform.setShiftKeyState(Screen::hasShiftDown);
        BeltEnergyStorage.setClientContents(
                id -> Minecraft.getInstance().isSameThread() ? ClientBeltCache.read(id) : Optional.empty());

        modEventBus.addListener((RegisterKeyMappingsEvent event) -> STKeyMappings.ALL.forEach(event::register));
        modEventBus.addListener((RegisterGuiOverlaysEvent event) -> event.registerAbove(
                VanillaGuiOverlay.HOTBAR.id(),
                ToolbeltHudLayer.ID,
                (gui, guiGraphics, partialTick, width, height) -> ToolbeltHudLayer.render(guiGraphics)));
        modEventBus.addListener((RegisterClientTooltipComponentFactoriesEvent event) ->
                event.register(ToolbeltTooltip.class, ClientToolbeltTooltip::new));
        modEventBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getType() == ModConfig.Type.CLIENT) ClientSettingsSync.sendToServer();
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            MenuScreens.register(STMenus.TOOLBELT.get(), ToolbeltScreen::new);
            ItemProperties.register(
                    STItems.MENU_OPENER.get(),
                    STUtils.id("filled"),
                    (stack, level, entity, seed) ->
                            MenuOpenerItem.getContained(stack).isEmpty() ? 0.0f : 1.0f);
        }));
    }

    /** 戻り値をLocalPlayerにすると、専用サーバーでも呼び出し元の検証時に読み込まれてしまう */
    @Nullable public static Player getPlayer() {
        return Minecraft.getInstance().player;
    }
}
