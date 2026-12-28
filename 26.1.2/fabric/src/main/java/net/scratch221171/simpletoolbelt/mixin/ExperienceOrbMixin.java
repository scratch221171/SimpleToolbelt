package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.scratch221171.simpletoolbelt.common.STEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
    /** 装備品の修繕で余った経験値を使う。再帰するrepairPlayerItemsには割り込まない */
    @ModifyVariable(method = "playerTouch", at = @At("STORE"), ordinal = 0)
    private int simpletoolbelt$repairBeltTools(int remainingXp, Player player) {
        return player instanceof ServerPlayer serverPlayer
                ? STEvents.repairBeltTools(serverPlayer, remainingXp)
                : remainingXp;
    }
}
