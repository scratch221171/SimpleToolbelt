package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.scratch221171.simpletoolbelt.common.item.SelectionReturn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 持ち替えた道具が手から離れたら、直前の持ち物の記録を消す。HEADは通信スレッドでも呼ばれる */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleSetCarriedItem", at = @At("RETURN"))
    private void simpletoolbelt$onHotbarSlotSelected(CallbackInfo ci) {
        SelectionReturn.onHotbarSlotSelected(player);
    }

    /** 採掘の操作では、自動切り替えや道具の破損で手持ちが変わる */
    @Inject(method = "handlePlayerAction", at = @At("RETURN"))
    private void simpletoolbelt$onHeldItemMoved(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        switch (packet.getAction()) {
            case DROP_ITEM, DROP_ALL_ITEMS, SWAP_ITEM_WITH_OFFHAND -> SelectionReturn.onItemsMoved(player);
            default -> {}
        }
    }

    @Inject(
            method = {"handleContainerClick", "handleSetCreativeModeSlot"},
            at = @At("RETURN"))
    private void simpletoolbelt$onItemsMovedInMenu(CallbackInfo ci) {
        SelectionReturn.onItemsMoved(player);
    }

    @Inject(method = "handlePickItem", at = @At("RETURN"))
    private void simpletoolbelt$onItemPicked(CallbackInfo ci) {
        SelectionReturn.forget(player);
    }
}
