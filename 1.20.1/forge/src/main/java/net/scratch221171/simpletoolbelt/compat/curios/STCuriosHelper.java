package net.scratch221171.simpletoolbelt.compat.curios;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public class STCuriosHelper {

    public static Optional<ItemStack> findBelt(LivingEntity livingEntity, Predicate<ItemStack> filter) {
        return CuriosApi.getCuriosInventory(livingEntity).resolve().flatMap(iCuriosItemHandler -> iCuriosItemHandler
                .findFirstCurio(stack -> stack.getItem() instanceof ToolbeltItem && filter.test(stack))
                .map(SlotResult::stack));
    }
}
