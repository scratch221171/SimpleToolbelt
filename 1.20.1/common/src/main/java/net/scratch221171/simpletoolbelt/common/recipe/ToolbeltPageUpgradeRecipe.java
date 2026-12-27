package net.scratch221171.simpletoolbelt.common.recipe;

import com.google.gson.JsonObject;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;
import net.scratch221171.simpletoolbelt.common.item.STItemData;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STRecipeSerializers;
import net.scratch221171.simpletoolbelt.config.ServerConfig;
import org.jspecify.annotations.NonNull;

public class ToolbeltPageUpgradeRecipe implements SmithingRecipe {
    private static final int TEMPLATE_SLOT = 0;
    private static final int BASE_SLOT = 1;
    private static final int ADDITION_SLOT = 2;

    private final ResourceLocation id;
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;

    public ToolbeltPageUpgradeRecipe(ResourceLocation id, Ingredient template, Ingredient base, Ingredient addition) {
        this.id = id;
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(Container input, @NonNull Level level) {
        ItemStack belt = input.getItem(BASE_SLOT);
        return template.test(input.getItem(TEMPLATE_SLOT))
                && base.test(belt)
                && addition.test(input.getItem(ADDITION_SLOT))
                && belt.getItem() instanceof ToolbeltItem
                && STItemData.getExtraPages(belt) < ServerConfig.Item.MAX_EXTRA_PAGES.getAsInt();
    }

    @Override
    public @NonNull ItemStack assemble(Container input, @NonNull RegistryAccess registries) {
        ItemStack result = input.getItem(BASE_SLOT).copy();
        STItemData.setExtraPages(result, STItemData.getExtraPages(result) + 1);
        return result;
    }

    @Override
    public @NonNull ItemStack getResultItem(@NonNull RegistryAccess registries) {
        return new ItemStack(STItems.TOOLBELT.get());
    }

    @Override
    public boolean isTemplateIngredient(@NonNull ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(@NonNull ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(@NonNull ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public boolean isIncomplete() {
        return Stream.of(template, base, addition).anyMatch(ingredient -> ingredient.getItems().length == 0);
    }

    @Override
    public @NonNull ResourceLocation getId() {
        return id;
    }

    @Override
    public @NonNull RecipeSerializer<?> getSerializer() {
        return STRecipeSerializers.PAGE_UPGRADE.get();
    }

    public static class Serializer implements RecipeSerializer<ToolbeltPageUpgradeRecipe> {
        @Override
        public @NonNull ToolbeltPageUpgradeRecipe fromJson(@NonNull ResourceLocation id, JsonObject json) {
            return new ToolbeltPageUpgradeRecipe(
                    id,
                    Ingredient.fromJson(json.get("template")),
                    Ingredient.fromJson(json.get("base")),
                    Ingredient.fromJson(json.get("addition")));
        }

        @Override
        public ToolbeltPageUpgradeRecipe fromNetwork(@NonNull ResourceLocation id, @NonNull FriendlyByteBuf buffer) {
            return new ToolbeltPageUpgradeRecipe(
                    id, Ingredient.fromNetwork(buffer), Ingredient.fromNetwork(buffer), Ingredient.fromNetwork(buffer));
        }

        @Override
        public void toNetwork(@NonNull FriendlyByteBuf buffer, ToolbeltPageUpgradeRecipe recipe) {
            recipe.template.toNetwork(buffer);
            recipe.base.toNetwork(buffer);
            recipe.addition.toNetwork(buffer);
        }
    }
}
