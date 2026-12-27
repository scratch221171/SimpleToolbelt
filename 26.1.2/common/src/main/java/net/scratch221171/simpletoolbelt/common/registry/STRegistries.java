package net.scratch221171.simpletoolbelt.common.registry;

public final class STRegistries {
    private STRegistries() {}

    public static void init() {
        STDataComponents.init();
        STItems.init();
        STMenus.init();
        STRecipeSerializers.init();
    }
}
