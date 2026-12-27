package net.scratch221171.simpletoolbelt.datagen.model;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;

public class STModelProvider extends ModelProvider {
    public STModelProvider(PackOutput output) {
        super(output, Const.MOD_ID);
    }

    @Override
    protected void registerModels(@NonNull BlockModelGenerators blockModels, @NonNull ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(STItems.TOOLBELT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(STItems.NETHERITE_TOOLBELT.get(), ModelTemplates.FLAT_ITEM);
        menuOpener(itemModels);
    }

    private static void menuOpener(ItemModelGenerators itemModels) {
        Item item = STItems.MENU_OPENER.get();
        itemModels.generateBooleanDispatch(
                item,
                ItemModelUtils.hasComponent(STDataComponents.WRAPPED_ITEM.get()),
                ItemModelUtils.plainModel(itemModels.createFlatItemModel(item, "_filled", ModelTemplates.FLAT_ITEM)),
                ItemModelUtils.plainModel(itemModels.createFlatItemModel(item, ModelTemplates.FLAT_ITEM)));
    }
}
