package net.scratch221171.simpletoolbelt.client.mixin;

import net.minecraft.client.ToggleKeyMapping;
import net.scratch221171.simpletoolbelt.client.keymap.ScreenReleasedToggle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin implements ScreenReleasedToggle {
    @Shadow
    private boolean releasedByScreenWhenDown;

    @Override
    public boolean simpletoolbelt$wasOnBeforeScreen() {
        return releasedByScreenWhenDown;
    }
}
