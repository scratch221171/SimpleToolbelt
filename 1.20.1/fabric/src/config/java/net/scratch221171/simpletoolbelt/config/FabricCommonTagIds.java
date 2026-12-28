package net.scratch221171.simpletoolbelt.config;

import net.minecraft.resources.ResourceLocation;

public final class FabricCommonTagIds implements CommonTagIds {
    @Override
    public ResourceLocation tools() {
        return id("tools");
    }

    @Override
    public ResourceLocation netherStars() {
        return id("nether_stars");
    }

    @Override
    public ResourceLocation netheriteIngots() {
        return id("netherite_ingots");
    }

    @Override
    public ResourceLocation goldNuggets() {
        return id("gold_nuggets");
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation("c", path);
    }
}
