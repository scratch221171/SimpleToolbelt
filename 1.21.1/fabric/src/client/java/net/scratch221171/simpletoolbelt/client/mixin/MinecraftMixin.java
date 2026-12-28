package net.scratch221171.simpletoolbelt.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.client.ClientBeltActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @ModifyArg(
            method = "pickBlock",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/player/Inventory;findSlotMatchingItem(Lnet/minecraft/world/item/ItemStack;)I"))
    private ItemStack simpletoolbelt$pickFromBelt(ItemStack picked) {
        ClientBeltActions.pickIfOnlyInBelt(picked);
        return picked;
    }
}
