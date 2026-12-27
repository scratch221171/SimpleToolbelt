package net.scratch221171.simpletoolbelt.datagen;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.datagen.boostrap.STBootStrap;
import net.scratch221171.simpletoolbelt.datagen.compat.curios.STCuriosDatagenCompat;
import net.scratch221171.simpletoolbelt.datagen.lang.STEnglishLangProvider;
import net.scratch221171.simpletoolbelt.datagen.lang.STJapaneseLangProvider;
import net.scratch221171.simpletoolbelt.datagen.model.STModelProvider;
import net.scratch221171.simpletoolbelt.datagen.recipe.STRecipeProvider;
import net.scratch221171.simpletoolbelt.datagen.tag.STEnchantmentTagsProvider;
import net.scratch221171.simpletoolbelt.datagen.tag.STItemTagsProvider;

@EventBusSubscriber(modid = Const.MOD_ID)
public class STDataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        Const.LOGGER.info("Loading DataGenerators");

        event.createDatapackRegistryObjects(STBootStrap.getRegistrySetBuilder());
        event.createProvider(STRecipeProvider.Runner::new);
        event.createProvider(STItemTagsProvider::new);
        event.createProvider(STEnchantmentTagsProvider::new);
        STCuriosDatagenCompat.register(event);
        event.createProvider(STModelProvider::new);
        event.createProvider(STEnglishLangProvider::new);
        event.createProvider(STJapaneseLangProvider::new);
    }
}
