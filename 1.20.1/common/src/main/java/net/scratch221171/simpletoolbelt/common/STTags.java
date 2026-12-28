package net.scratch221171.simpletoolbelt.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.scratch221171.simpletoolbelt.config.CommonTagIds;

public class STTags {

    public static final class Items {

        public static final TagKey<Item> TOOLBELT = createItem(STUtils.id("toolbelt"));
        public static final TagKey<Item> CURIOS_BELT = createItem(new ResourceLocation("curios", "belt"));

        public static final TagKey<Item> NETHER_STARS = createItem(CommonTagIds.INSTANCE.netherStars());
        public static final TagKey<Item> NETHERITE_INGOTS = createItem(CommonTagIds.INSTANCE.netheriteIngots());
        public static final TagKey<Item> GOLD_NUGGETS = createItem(CommonTagIds.INSTANCE.goldNuggets());
    }

    private static TagKey<Item> createItem(final ResourceLocation name) {
        return TagKey.create(Registries.ITEM, name);
    }
}
