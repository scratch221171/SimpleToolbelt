package net.scratch221171.simpletoolbelt.common.registry;

import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STDataComponents {
    public static final Supplier<DataComponentType<UUID>> BELT_ID =
            register(Const.ID.DataComponent.BELT_ID, b -> b.persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static final Supplier<DataComponentType<Integer>> EXTRA_PAGES =
            register(Const.ID.DataComponent.EXTRA_PAGES, b -> b.persistent(ExtraCodecs.POSITIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<ItemContainerContents>> WRAPPED_ITEM =
            register(Const.ID.DataComponent.WRAPPED_ITEM, b -> b.persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC));

    private static <T> Supplier<DataComponentType<T>> register(
            String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return STPlatform.INSTANCE.register(BuiltInRegistries.DATA_COMPONENT_TYPE, name, () -> builderOperator
                .apply(DataComponentType.builder())
                .build());
    }

    static void init() {}
}
