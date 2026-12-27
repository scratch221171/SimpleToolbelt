package net.scratch221171.simpletoolbelt.common.registry;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.recipe.NetheriteToolbeltCloneRecipe;
import net.scratch221171.simpletoolbelt.common.recipe.ToolbeltPageUpgradeRecipe;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STRecipeSerializers {
    public static final Supplier<RecipeSerializer<ToolbeltPageUpgradeRecipe>> PAGE_UPGRADE = register(
            Const.ID.Recipe.TOOLBELT_PAGE_UPGRADE,
            ToolbeltPageUpgradeRecipe.CODEC,
            ToolbeltPageUpgradeRecipe.STREAM_CODEC);

    public static final Supplier<RecipeSerializer<NetheriteToolbeltCloneRecipe>> NETHERITE_TOOLBELT_CLONE = register(
            Const.ID.Recipe.NETHERITE_TOOLBELT_CLONE,
            NetheriteToolbeltCloneRecipe.CODEC,
            NetheriteToolbeltCloneRecipe.STREAM_CODEC);

    private static <T extends Recipe<?>> Supplier<RecipeSerializer<T>> register(
            String name, MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
        return STPlatform.INSTANCE.register(
                BuiltInRegistries.RECIPE_SERIALIZER, name, () -> new RecipeSerializer<>(codec, streamCodec));
    }

    static void init() {}
}
