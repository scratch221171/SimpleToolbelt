package net.scratch221171.simpletoolbelt.config;

import java.util.ServiceLoader;
import net.minecraft.resources.ResourceLocation;

/** 1.20.1では、mod間で共有するタグの名前がローダーごとに異なる */
public interface CommonTagIds {
    CommonTagIds INSTANCE = ServiceLoader.load(CommonTagIds.class, CommonTagIds.class.getClassLoader())
            .findFirst()
            .orElseThrow();

    ResourceLocation tools();

    ResourceLocation netherStars();

    ResourceLocation netheriteIngots();

    ResourceLocation goldNuggets();
}
