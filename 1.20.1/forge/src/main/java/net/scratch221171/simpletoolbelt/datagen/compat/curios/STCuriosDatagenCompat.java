package net.scratch221171.simpletoolbelt.datagen.compat.curios;

import net.minecraftforge.data.event.GatherDataEvent;

public final class STCuriosDatagenCompat {
    private STCuriosDatagenCompat() {}

    public static void register(GatherDataEvent event) {
        event.getGenerator()
                .addProvider(
                        event.includeServer(),
                        new STCuriosDataProvider(
                                event.getGenerator().getPackOutput(),
                                event.getLookupProvider(),
                                event.getExistingFileHelper()));
    }
}
