package net.scratch221171.simpletoolbelt.common.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STRecipeSerializers;
import org.jspecify.annotations.NonNull;

public class NetheriteToolbeltCloneRecipe extends NormalCraftingRecipe {
    public static final MapCodec<NetheriteToolbeltCloneRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
                    CraftingBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
                    Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(r -> r.ingredients))
            .apply(i, NetheriteToolbeltCloneRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetheriteToolbeltCloneRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Recipe.CommonInfo.STREAM_CODEC,
                    r -> r.commonInfo,
                    CraftingBookInfo.STREAM_CODEC,
                    r -> r.bookInfo,
                    Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
                    r -> r.ingredients,
                    NetheriteToolbeltCloneRecipe::new);

    private final List<Ingredient> ingredients;

    public NetheriteToolbeltCloneRecipe(
            Recipe.CommonInfo commonInfo, CraftingBookInfo bookInfo, List<Ingredient> ingredients) {
        super(commonInfo, bookInfo);
        this.ingredients = ingredients;
    }

    @Override
    public boolean matches(CraftingInput input, @NonNull Level level) {
        return input.ingredientCount() == ingredients.size()
                && input.stackedContents().canCraft(this, null)
                && input.items().stream().anyMatch(stack -> stack.has(STDataComponents.BELT_ID.get()));
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        return input.items().stream()
                .filter(stack -> stack.is(STItems.NETHERITE_TOOLBELT.get()))
                .findFirst()
                .map(belt -> belt.copyWithCount(1))
                .orElse(ItemStack.EMPTY);
    }

    @Override
    protected @NonNull PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(ingredients);
    }

    @Override
    public @NonNull List<RecipeDisplay> display() {
        return List.of(new ShapelessCraftingRecipeDisplay(
                ingredients.stream().map(Ingredient::display).toList(),
                new SlotDisplay.ItemSlotDisplay(STItems.NETHERITE_TOOLBELT.get()),
                new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }

    @Override
    public @NonNull RecipeSerializer<NetheriteToolbeltCloneRecipe> getSerializer() {
        return STRecipeSerializers.NETHERITE_TOOLBELT_CLONE.get();
    }
}
