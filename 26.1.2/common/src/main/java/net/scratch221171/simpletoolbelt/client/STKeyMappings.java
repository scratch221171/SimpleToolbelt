package net.scratch221171.simpletoolbelt.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.STUtils;
import org.lwjgl.glfw.GLFW;

public class STKeyMappings {

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(STUtils.id("main"));

    public static final KeyMapping OPEN_RADIAL_MENU = create(Const.LangKey.Key.RADIAL_MENU, GLFW.GLFW_KEY_R);

    public static final KeyMapping TOGGLE_AUTO_SWITCH =
            create(Const.LangKey.Key.TOGGLE_AUTO_SWITCH, GLFW.GLFW_KEY_LEFT_ALT);

    public static final KeyMapping RETURN_TO_PREVIOUS =
            create(Const.LangKey.Key.RETURN_TO_PREVIOUS, InputConstants.UNKNOWN.getValue());

    public static final List<KeyMapping> ALL = List.of(OPEN_RADIAL_MENU, TOGGLE_AUTO_SWITCH, RETURN_TO_PREVIOUS);

    private static KeyMapping create(String name, int keyCode) {
        return STClientPlatform.INSTANCE.createInGameKeyMapping(name, InputConstants.Type.KEYSYM, keyCode, CATEGORY);
    }
}
