package net.scratch221171.simpletoolbelt.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.entity.player.Inventory;
import net.scratch221171.simpletoolbelt.client.hud.HotbarScrollHandler;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(
            method = "onButton",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/Minecraft;getOverlay()Lnet/minecraft/client/gui/screens/Overlay;",
                            ordinal = 0))
    private void simpletoolbelt$dispatchMouseButton(
            long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        ToolbeltKeyDispatcher.onMouseButton(buttonInfo.button(), action);
    }

    @WrapWithCondition(
            method = "onScroll",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
    private boolean simpletoolbelt$scrollIntoBelt(
            Inventory inventory, int slot, long window, double deltaX, double deltaY) {
        return !HotbarScrollHandler.scroll(deltaX, deltaY);
    }
}
