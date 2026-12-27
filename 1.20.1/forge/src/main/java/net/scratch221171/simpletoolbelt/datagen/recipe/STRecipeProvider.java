package net.scratch221171.simpletoolbelt.datagen.recipe;

import java.util.function.Consumer;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.Tags;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STTags;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STRecipeSerializers;
import org.jspecify.annotations.NonNull;

public class STRecipeProvider extends RecipeProvider {
    public STRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(@NonNull Consumer<FinishedRecipe> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, STItems.TOOLBELT.get())
                .pattern("#,#")
                .define('#', Items.LEATHER)
                .define(',', Tags.Items.NUGGETS_GOLD)
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(output);

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(STItems.TOOLBELT.get()),
                        Ingredient.of(Tags.Items.INGOTS_NETHERITE),
                        RecipeCategory.MISC,
                        STItems.NETHERITE_TOOLBELT.get())
                .unlocks("has_template", has(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE))
                .save(output, STUtils.id(Const.ID.Item.NETHERITE_TOOLBELT));

        ToolbeltPageUpgradeRecipeBuilder.upgrade(
                        Ingredient.of(Items.LEATHER),
                        Ingredient.of(STTags.Items.TOOLBELT),
                        Ingredient.of(Tags.Items.NUGGETS_IRON))
                .unlockedBy("has_toolbelt", has(STTags.Items.TOOLBELT))
                .save(output, STUtils.id(Const.ID.Recipe.TOOLBELT_PAGE_UPGRADE));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, STItems.MENU_OPENER.get())
                .requires(Tags.Items.STRING)
                .requires(Tags.Items.LEATHER)
                .requires(Items.SPYGLASS)
                .unlockedBy("has_toolbelt", has(STTags.Items.TOOLBELT))
                .save(output);

        SpecialRecipeBuilder.special(STRecipeSerializers.NETHERITE_TOOLBELT_CLONE.get())
                .save(
                        output,
                        STUtils.id(Const.ID.Recipe.NETHERITE_TOOLBELT_CLONE).toString());
    }
}
