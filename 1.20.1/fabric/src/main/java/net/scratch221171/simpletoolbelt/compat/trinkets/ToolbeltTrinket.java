package net.scratch221171.simpletoolbelt.compat.trinkets;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.registry.STItems;

public class ToolbeltTrinket implements Trinket {
    public static void register() {
        ToolbeltTrinket trinket = new ToolbeltTrinket();
        TrinketsApi.registerTrinket(STItems.TOOLBELT.get(), trinket);
        TrinketsApi.registerTrinket(STItems.NETHERITE_TOOLBELT.get(), trinket);
    }

    /** Curiosと違い、Trinketsは装着中のアイテムのinventoryTickを呼ばない */
    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
        stack.inventoryTick(entity.level(), entity, -1, false);
    }
}
