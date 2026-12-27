package net.scratch221171.simpletoolbelt.common.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.recipe.NetheriteToolbeltCloneRecipe;
import net.scratch221171.simpletoolbelt.common.recipe.ToolbeltPageUpgradeRecipe;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STRecipeSerializers {
    public static final Supplier<RecipeSerializer<ToolbeltPageUpgradeRecipe>> PAGE_UPGRADE =
            register(Const.ID.Recipe.TOOLBELT_PAGE_UPGRADE, ToolbeltPageUpgradeRecipe.Serializer::new);

    public static final Supplier<RecipeSerializer<NetheriteToolbeltCloneRecipe>> NETHERITE_TOOLBELT_CLONE = register(
            Const.ID.Recipe.NETHERITE_TOOLBELT_CLONE,
            () -> new SimpleCraftingRecipeSerializer<>(NetheriteToolbeltCloneRecipe::new));

    private static <T extends RecipeSerializer<?>> Supplier<T> register(String name, Supplier<T> factory) {
        return STPlatform.INSTANCE.register(BuiltInRegistries.RECIPE_SERIALIZER, name, factory);
    }

    static void init() {}
}
