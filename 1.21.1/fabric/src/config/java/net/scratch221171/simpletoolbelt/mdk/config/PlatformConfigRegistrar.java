package net.scratch221171.simpletoolbelt.mdk.config;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import java.util.List;
import net.neoforged.fml.config.ModConfig;

public final class PlatformConfigRegistrar {
    private PlatformConfigRegistrar() {}

    public static void registerAll(String modId, List<VersionedConfigSpec.BoundConfig> configs) {
        for (var config : configs) {
            config.optionalFileName()
                    .ifPresentOrElse(
                            fileName -> NeoForgeConfigRegistry.INSTANCE.register(
                                    modId, toType(config.side()), config.spec(), fileName),
                            () -> NeoForgeConfigRegistry.INSTANCE.register(
                                    modId, toType(config.side()), config.spec()));
        }
    }

    private static ModConfig.Type toType(ConfigSide side) {
        return switch (side) {
            case LOCAL -> ModConfig.Type.COMMON;
            case SYNCED -> ModConfig.Type.SERVER;
            case CLIENT -> ModConfig.Type.CLIENT;
        };
    }
}
