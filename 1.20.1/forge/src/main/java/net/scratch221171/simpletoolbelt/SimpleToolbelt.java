package net.scratch221171.simpletoolbelt;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.scratch221171.simpletoolbelt.client.SimpleToolbeltClient;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STRegistries;
import net.scratch221171.simpletoolbelt.config.VersionedModConfigs;
import net.scratch221171.simpletoolbelt.mdk.config.PlatformConfigRegistrar;
import net.scratch221171.simpletoolbelt.mdk.config.VersionedConfigSpec;
import net.scratch221171.simpletoolbelt.network.ForgeNetwork;
import net.scratch221171.simpletoolbelt.platform.ForgePlatform;

@Mod(Const.MOD_ID)
public class SimpleToolbelt {
    public SimpleToolbelt() {
        Const.LOGGER.debug(Const.INITIALIZING, STUtils.id("1.20.1-forge"));
        PlatformConfigRegistrar.registerAll(VersionedConfigSpec.bindAll(VersionedModConfigs.ALL));

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        STRegistries.init();
        ForgePlatform.registerAll(modEventBus);
        ForgeNetwork.register();

        modEventBus.addListener(SimpleToolbelt::buildCreativeTabContents);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SimpleToolbeltClient.init(modEventBus));
    }

    public static void buildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) return;

        ItemStack toolbelt = new ItemStack(STItems.TOOLBELT.get());
        ItemStack netheriteToolbelt = new ItemStack(STItems.NETHERITE_TOOLBELT.get());
        insertAfter(event, new ItemStack(Items.LEAD), toolbelt);
        insertAfter(event, toolbelt, netheriteToolbelt);
        insertAfter(event, netheriteToolbelt, new ItemStack(STItems.MENU_OPENER.get()));
    }

    private static void insertAfter(BuildCreativeModeTabContentsEvent event, ItemStack existing, ItemStack added) {
        event.getEntries().putAfter(existing, added, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }
}
