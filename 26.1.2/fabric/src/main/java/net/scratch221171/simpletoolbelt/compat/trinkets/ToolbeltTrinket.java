package net.scratch221171.simpletoolbelt.compat.trinkets;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.registry.STItems;

public class ToolbeltTrinket implements TrinketCallback {
    public static void register() {
        ToolbeltTrinket trinket = new ToolbeltTrinket();
        TrinketCallback.setCallback(STItems.TOOLBELT.get(), trinket);
        TrinketCallback.setCallback(STItems.NETHERITE_TOOLBELT.get(), trinket);
    }

    /** Curiosと違い、Trinketsは装着中のアイテムのinventoryTickを呼ばない */
    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level) stack.getItem().inventoryTick(stack, level, entity, null);
    }
}
