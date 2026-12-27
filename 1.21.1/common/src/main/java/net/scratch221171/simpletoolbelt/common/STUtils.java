package net.scratch221171.simpletoolbelt.common;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public final class STUtils {

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Const.MOD_ID, path);
    }

    public static boolean anyMatch(ItemStack stack, List<String> rlEntries) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        for (String e : rlEntries) {
            boolean isTag = e.startsWith("#");
            ResourceLocation rl = ResourceLocation.tryParse(isTag ? e.substring(1) : e);
            if (rl == null) continue;
            if (isTag ? stack.is(TagKey.create(Registries.ITEM, rl)) : id.equals(rl)) return true;
        }
        return false;
    }

    public static boolean isSameItem(ItemStack stack1, ItemStack stack2) {
        return ItemStack.isSameItem(stack1, stack2)
                && stack1.getDisplayName()
                        .getString()
                        .equals(stack2.getDisplayName().getString());
    }

    public static Optional<ItemStack> findAnyBelt(Player player) {
        return findBelt(player, stack -> true, stack -> true);
    }

    public static Optional<ItemStack> findAnyBeltWithCondition(Player player, Predicate<ItemStack> filter) {
        return findBelt(player, stack -> true, filter);
    }

    public static Optional<ItemStack> findBelt(Player player, UUID id) {
        Predicate<ItemStack> hasId = stack -> id.equals(stack.get(STDataComponents.BELT_ID.get()));
        return findBelt(player, hasId, hasId);
    }

    private static Optional<ItemStack> findBelt(
            Player player, Predicate<ItemStack> accessoryFilter, Predicate<ItemStack> inventoryFilter) {
        ItemStack mainhand = player.getMainHandItem();
        if (mainhand.getItem() instanceof ToolbeltItem && inventoryFilter.test(mainhand)) return Optional.of(mainhand);
        return STPlatform.INSTANCE
                .findBeltInAccessorySlots(player, accessoryFilter)
                .or(() -> {
                    Inventory inv = player.getInventory();
                    for (int i = 0; i < inv.getContainerSize(); i++) {
                        ItemStack stack = inv.getItem(i);
                        if (stack.getItem() instanceof ToolbeltItem && inventoryFilter.test(stack)) {
                            return Optional.of(stack);
                        }
                    }
                    return Optional.empty();
                });
    }
}
