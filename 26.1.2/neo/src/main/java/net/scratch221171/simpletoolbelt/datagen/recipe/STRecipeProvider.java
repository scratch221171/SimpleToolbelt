package net.scratch221171.simpletoolbelt.datagen.recipe;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STTags;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.recipe.NetheriteToolbeltCloneRecipe;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;

public class STRecipeProvider extends RecipeProvider {
    private STRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.MISC, STItems.TOOLBELT.get())
                .pattern("#,#")
                .define('#', Items.LEATHER)
                .define(',', Tags.Items.NUGGETS_GOLD)
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(output);

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(STItems.TOOLBELT.get()),
                        tag(Tags.Items.INGOTS_NETHERITE),
                        RecipeCategory.MISC,
                        STItems.NETHERITE_TOOLBELT.get())
                .unlocks("has_template", has(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE))
                .save(output, key(Const.ID.Item.NETHERITE_TOOLBELT));

        ToolbeltPageUpgradeRecipeBuilder.upgrade(
                        Ingredient.of(Items.LEATHER), tag(STTags.Items.TOOLBELT), tag(Tags.Items.NUGGETS_IRON))
                .unlockedBy("has_toolbelt", has(STTags.Items.TOOLBELT))
                .save(output, key(Const.ID.Recipe.TOOLBELT_PAGE_UPGRADE));

        shapeless(RecipeCategory.MISC, STItems.MENU_OPENER.get())
                .requires(Tags.Items.STRINGS)
                .requires(Tags.Items.LEATHERS)
                .requires(Items.SPYGLASS)
                .unlockedBy("has_toolbelt", has(STTags.Items.TOOLBELT))
                .save(output);

        SpecialRecipeBuilder.special(() -> new NetheriteToolbeltCloneRecipe(
                        new Recipe.CommonInfo(true),
                        new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                        List.of(
                                Ingredient.of(STItems.NETHERITE_TOOLBELT.get()),
                                tag(STTags.Items.NETHER_STARS),
                                tag(STTags.Items.NETHERITE_INGOTS),
                                Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                                Ingredient.of(Items.LEATHER),
                                Ingredient.of(Items.LEATHER),
                                tag(STTags.Items.GOLD_NUGGETS))))
                .save(output, key(Const.ID.Recipe.NETHERITE_TOOLBELT_CLONE));
    }

    private static ResourceKey<Recipe<?>> key(String name) {
        return ResourceKey.create(Registries.RECIPE, STUtils.id(name));
    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected @NonNull RecipeProvider createRecipeProvider(
                HolderLookup.@NonNull Provider registries, @NonNull RecipeOutput output) {
            return new STRecipeProvider(registries, output);
        }

        @Override
        public @NonNull String getName() {
            return "Recipes: " + Const.MOD_ID;
        }
    }
}
