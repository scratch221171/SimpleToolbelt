package net.scratch221171.simpletoolbelt.client.keymap;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.scratch221171.simpletoolbelt.client.gui.ToolbeltRadialMenuScreen;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudEntries;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import org.lwjgl.glfw.GLFW;

public final class ToolbeltKeyDispatcher {
    public static void onKey(KeyEvent event, int action) {
        if (action != GLFW.GLFW_PRESS) return; // リピート・解放は無視
        dispatch(InputConstants.getKey(event));
    }

    public static void onMouseButton(int button, int action) {
        if (action != GLFW.GLFW_PRESS) return;
        dispatch(InputConstants.Type.MOUSE.getOrCreate(button));
    }

    private static void dispatch(InputConstants.Key key) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && (mc.screen == null || mc.screen instanceof ToolbeltRadialMenuScreen)) {
            ToolbeltKeyMap.get(key).ifPresent(ref -> {
                ToolbeltHudEntries.forgetLastScrolled();
                // 後から届くと、持ち替えた後にホットバーを動かした扱いになる
                STClientPlatform.INSTANCE.sendSelectedHotbarSlotToServer();
                STClientPlatform.INSTANCE.sendToServer(new SelectBeltSlotPayload(ref.beltId(), ref.slot()));
            });
        }
    }
}
