package net.scratch221171.simpletoolbelt.common.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.HandyEnchantment;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STEnchantments {
    public static final Supplier<Enchantment> HANDY = STPlatform.INSTANCE.register(
            BuiltInRegistries.ENCHANTMENT,
            Const.ID.Enchantments.HANDY,
            () -> new HandyEnchantment(STPlatform.INSTANCE.createEnchantmentCategory(
                    "SIMPLETOOLBELT_TOOLBELT", ToolbeltItem.class::isInstance)));

    static void init() {}
}
