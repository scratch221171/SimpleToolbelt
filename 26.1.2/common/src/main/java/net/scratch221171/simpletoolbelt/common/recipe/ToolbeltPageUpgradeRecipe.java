package net.scratch221171.simpletoolbelt.common.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.level.Level;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.registry.STRecipeSerializers;
import net.scratch221171.simpletoolbelt.config.ServerConfig;
import org.jspecify.annotations.NonNull;

public class ToolbeltPageUpgradeRecipe extends SimpleSmithingRecipe {
    public static final MapCodec<ToolbeltPageUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
                    Ingredient.CODEC.optionalFieldOf("template").forGetter(r -> r.template),
                    Ingredient.CODEC.fieldOf("base").forGetter(r -> r.base),
                    Ingredient.CODEC.fieldOf("addition").forGetter(r -> r.addition))
            .apply(i, ToolbeltPageUpgradeRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToolbeltPageUpgradeRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Recipe.CommonInfo.STREAM_CODEC,
                    r -> r.commonInfo,
                    Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC,
                    r -> r.template,
                    Ingredient.CONTENTS_STREAM_CODEC,
                    r -> r.base,
                    Ingredient.CONTENTS_STREAM_CODEC,
                    r -> r.addition,
                    ToolbeltPageUpgradeRecipe::new);

    private final Optional<Ingredient> template;
    private final Ingredient base;
    private final Ingredient addition;

    public ToolbeltPageUpgradeRecipe(
            Recipe.CommonInfo commonInfo, Optional<Ingredient> template, Ingredient base, Ingredient addition) {
        super(commonInfo);
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(@NonNull SmithingRecipeInput input, @NonNull Level level) {
        ItemStack belt = input.base();
        return super.matches(input, level)
                && belt.getItem() instanceof ToolbeltItem
                && belt.getOrDefault(STDataComponents.EXTRA_PAGES.get(), 0)
                        < ServerConfig.Item.MAX_EXTRA_PAGES.getAsInt();
    }

    @Override
    public @NonNull ItemStack assemble(SmithingRecipeInput input) {
        ItemStack result = input.base().copy();
        result.set(STDataComponents.EXTRA_PAGES.get(), result.getOrDefault(STDataComponents.EXTRA_PAGES.get(), 0) + 1);
        return result;
    }

    @Override
    public @NonNull Optional<Ingredient> templateIngredient() {
        return template;
    }

    @Override
    public @NonNull Ingredient baseIngredient() {
        return base;
    }

    @Override
    public @NonNull Optional<Ingredient> additionIngredient() {
        return Optional.of(addition);
    }

    @Override
    protected @NonNull PlacementInfo createPlacementInfo() {
        return PlacementInfo.createFromOptionals(List.of(template, Optional.of(base), Optional.of(addition)));
    }

    @Override
    public @NonNull List<RecipeDisplay> display() {
        return List.of(new SmithingRecipeDisplay(
                Ingredient.optionalIngredientToDisplay(template),
                base.display(),
                addition.display(),
                new SlotDisplay.ItemSlotDisplay(STItems.TOOLBELT.get()),
                new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
    }

    @Override
    public @NonNull RecipeSerializer<ToolbeltPageUpgradeRecipe> getSerializer() {
        return STRecipeSerializers.PAGE_UPGRADE.get();
    }
}
