package net.scratch221171.simpletoolbelt;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.energy.BeltEnergyStorage;
import net.scratch221171.simpletoolbelt.common.registry.*;
import net.scratch221171.simpletoolbelt.config.VersionedModConfigs;
import net.scratch221171.simpletoolbelt.mdk.config.PlatformConfigRegistrar;
import net.scratch221171.simpletoolbelt.mdk.config.VersionedConfigSpec;
import net.scratch221171.simpletoolbelt.platform.NeoPlatform;

@Mod(Const.MOD_ID)
public class SimpleToolbelt {
    public SimpleToolbelt(IEventBus modEventBus, ModContainer modContainer) {
        Const.LOGGER.debug(Const.INITIALIZING, STUtils.id("1.21.1-neo"));
        PlatformConfigRegistrar.registerAll(modContainer, VersionedConfigSpec.bindAll(VersionedModConfigs.ALL));

        STRegistries.init();
        NeoPlatform.registerAll(modEventBus);
        STAttachments.register(modEventBus);

        modEventBus.addListener(SimpleToolbelt::buildCreativeTabContents);
        modEventBus.addListener(SimpleToolbelt::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, context) -> new BeltEnergyStorage(stack),
                STItems.TOOLBELT.get(),
                STItems.NETHERITE_TOOLBELT.get());
    }

    public static void buildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) {
            return;
        }

        event.insertAfter(
                Items.LEAD.getDefaultInstance(),
                new ItemStack(STItems.TOOLBELT.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.insertAfter(
                new ItemStack(STItems.TOOLBELT.get()),
                new ItemStack(STItems.NETHERITE_TOOLBELT.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.insertAfter(
                new ItemStack(STItems.NETHERITE_TOOLBELT.get()),
                new ItemStack(STItems.MENU_OPENER.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }
}
