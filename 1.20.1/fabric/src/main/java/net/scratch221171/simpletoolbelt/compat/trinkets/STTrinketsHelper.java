package net.scratch221171.simpletoolbelt.compat.trinkets;

import dev.emi.trinkets.api.TrinketsApi;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;

public class STTrinketsHelper {

    public static Optional<ItemStack> findBelt(LivingEntity livingEntity, Predicate<ItemStack> filter) {
        return TrinketsApi.getTrinketComponent(livingEntity)
                .flatMap(component ->
                        component
                                .getEquipped(stack -> stack.getItem() instanceof ToolbeltItem && filter.test(stack))
                                .stream()
                                .map(Tuple::getB)
                                .findFirst());
    }
}
