package net.scratch221171.simpletoolbelt.client.keymap;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.scratch221171.simpletoolbelt.client.gui.ToolbeltRadialMenuScreen;
import org.lwjgl.glfw.GLFW;

/** 画面を開くとすべてのキーが離された扱いになるが、ラジアルメニューの間は移動のキーだけ効かせる */
public final class RadialMenuMovement {
    private RadialMenuMovement() {}

    public static boolean isHeldInRadialMenu(KeyMapping mapping) {
        Minecraft mc = Minecraft.getInstance();
        return mc != null
                && mc.screen instanceof ToolbeltRadialMenuScreen
                && movementKeys(mc.options).contains(mapping)
                && (isToggled(mc.options, mapping)
                        ? mapping instanceof ScreenReleasedToggle toggle && toggle.simpletoolbelt$wasOnBeforeScreen()
                        : isPhysicallyDown(mc, mapping));
    }

    /** バニラは、マウスボタンやmacOSではキーの状態を復元せず、押したままの切り替え式のキーは反転させてしまう */
    public static void keepWhile(Runnable closeScreen) {
        Minecraft mc = Minecraft.getInstance();
        List<KeyMapping> held = movementKeys(mc.options).stream()
                // InvMoveは、離したスニークキーを画面の間だけ押した扱いにする
                .filter(mapping -> isToggled(mc.options, mapping) ? mapping.isDown() : isPhysicallyDown(mc, mapping))
                .toList();
        closeScreen.run();
        if (mc.screen != null) return;

        for (KeyMapping mapping : movementKeys(mc.options)) {
            boolean shouldBeDown = held.contains(mapping);
            if (mapping.isDown() == shouldBeDown) continue;
            // 切り替え式のキーは、trueを渡すたびに反転する
            mapping.setDown(shouldBeDown || isToggled(mc.options, mapping));
        }
    }

    private static List<KeyMapping> movementKeys(Options options) {
        return List.of(
                options.keyUp,
                options.keyDown,
                options.keyLeft,
                options.keyRight,
                options.keyJump,
                options.keyShift,
                options.keySprint);
    }

    private static boolean isToggled(Options options, KeyMapping mapping) {
        return mapping == options.keyShift && options.toggleCrouch().get()
                || mapping == options.keySprint && options.toggleSprint().get();
    }

    private static boolean isPhysicallyDown(Minecraft mc, KeyMapping mapping) {
        if (mapping.isUnbound()) return false;
        InputConstants.Key key = InputConstants.getKey(mapping.saveString());
        return switch (key.getType()) {
            case KEYSYM -> InputConstants.isKeyDown(mc.getWindow(), key.getValue());
            case MOUSE -> GLFW.glfwGetMouseButton(mc.getWindow().handle(), key.getValue()) == GLFW.GLFW_PRESS;
            case SCANCODE -> false;
        };
    }
}
