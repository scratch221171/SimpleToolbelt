package net.scratch221171.simpletoolbelt.config;

import net.minecraft.resources.ResourceLocation;

public final class ForgeCommonTagIds implements CommonTagIds {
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
        return id("ingots/netherite");
    }

    @Override
    public ResourceLocation goldNuggets() {
        return id("nuggets/gold");
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation("forge", path);
    }
}
