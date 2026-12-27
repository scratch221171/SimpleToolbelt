package net.scratch221171.simpletoolbelt.datagen;

import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.datagen.compat.curios.STCuriosDatagenCompat;
import net.scratch221171.simpletoolbelt.datagen.lang.STEnglishLangProvider;
import net.scratch221171.simpletoolbelt.datagen.lang.STJapaneseLangProvider;
import net.scratch221171.simpletoolbelt.datagen.model.STItemModelProvider;
import net.scratch221171.simpletoolbelt.datagen.recipe.STRecipeProvider;
import net.scratch221171.simpletoolbelt.datagen.tag.STItemTagsProvider;

@Mod.EventBusSubscriber(modid = Const.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class STDataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        Const.LOGGER.info("Loading DataGenerators");
        ExistingFileHelper fileHelper = event.getExistingFileHelper();

        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var registries = event.getLookupProvider();

        generator.addProvider(event.includeServer(), new STRecipeProvider(output));
        generator.addProvider(event.includeServer(), new STItemTagsProvider(output, registries, fileHelper));
        STCuriosDatagenCompat.register(event);
        generator.addProvider(event.includeClient(), new STItemModelProvider(output, fileHelper));
        generator.addProvider(event.includeClient(), new STEnglishLangProvider(output));
        generator.addProvider(event.includeClient(), new STJapaneseLangProvider(output));
    }
}
