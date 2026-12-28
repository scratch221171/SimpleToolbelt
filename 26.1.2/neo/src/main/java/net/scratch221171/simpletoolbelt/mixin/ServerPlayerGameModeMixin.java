package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.scratch221171.simpletoolbelt.common.item.AutoSwitchReturn;
import net.scratch221171.simpletoolbelt.common.item.DelayedBreak;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin implements DelayedBreak {
    @Shadow
    @Final
    protected ServerPlayer player;

    @Shadow
    private boolean hasDelayedDestroy;

    @Override
    public boolean simpletoolbelt$isBreakDelayed() {
        return hasDelayedDestroy;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void simpletoolbelt$returnAfterDelayedBreak(CallbackInfo ci) {
        if (!hasDelayedDestroy) AutoSwitchReturn.onNoDelayedBreak(player);
    }
}
