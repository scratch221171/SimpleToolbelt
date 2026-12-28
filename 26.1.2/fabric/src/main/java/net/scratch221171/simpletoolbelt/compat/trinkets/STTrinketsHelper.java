package net.scratch221171.simpletoolbelt.compat.trinkets;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

public class STTrinketsHelper {

    public static Optional<ItemStack> findBelt(LivingEntity livingEntity, Predicate<ItemStack> filter) {
        return TrinketsApi.getAttachment(livingEntity)
                .findFirst(stack -> stack.getItem() instanceof ToolbeltItem && filter.test(stack))
                .map(TrinketSlotAccess::get);
    }
}
