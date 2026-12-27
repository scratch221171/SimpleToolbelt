package net.scratch221171.simpletoolbelt.datagen.recipe;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.scratch221171.simpletoolbelt.common.registry.STRecipeSerializers;

public class ToolbeltPageUpgradeRecipeBuilder {
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    private ToolbeltPageUpgradeRecipeBuilder(Ingredient template, Ingredient base, Ingredient addition) {
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    public static ToolbeltPageUpgradeRecipeBuilder upgrade(Ingredient template, Ingredient base, Ingredient addition) {
        return new ToolbeltPageUpgradeRecipeBuilder(template, base, addition);
    }

    public ToolbeltPageUpgradeRecipeBuilder unlockedBy(String key, CriterionTriggerInstance criterion) {
        advancement.addCriterion(key, criterion);
        return this;
    }

    public void save(Consumer<FinishedRecipe> output, ResourceLocation id) {
        if (advancement.getCriteria().isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
        advancement
                .parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(RequirementsStrategy.OR);
        ResourceLocation advancementId = id.withPrefix("recipes/" + RecipeCategory.TOOLS.getFolderName() + "/");
        output.accept(new Result(id, template, base, addition, advancement, advancementId));
    }

    private record Result(
            ResourceLocation id,
            Ingredient template,
            Ingredient base,
            Ingredient addition,
            Advancement.Builder advancement,
            ResourceLocation advancementId)
            implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.add("template", template.toJson());
            json.add("base", base.toJson());
            json.add("addition", addition.toJson());
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return STRecipeSerializers.PAGE_UPGRADE.get();
        }

        @Override
        public JsonObject serializeAdvancement() {
            return advancement.serializeToJson();
        }

        @Override
        public ResourceLocation getAdvancementId() {
            return advancementId;
        }
    }
}
