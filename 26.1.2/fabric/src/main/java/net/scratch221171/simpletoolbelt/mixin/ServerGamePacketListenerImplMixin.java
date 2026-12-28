package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    /** 先に取り出しておけば、この後のバニラの処理が手元のアイテムを見つけて選ぶ */
    @ModifyArg(
            method = "handlePickItemFromBlock",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;tryPickItem(Lnet/minecraft/world/item/ItemStack;)V"))
    private ItemStack simpletoolbelt$pickFromBelt(ItemStack picked) {
        if (player.getInventory().findSlotMatchingItem(picked) < 0) ToolbeltItem.pickFromBelt(player, picked);
        return picked;
    }
}
