package net.scratch221171.simpletoolbelt.common.storage;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;

/**
 * Toolbeltの中身を管理するためのレコード
 *
 * @param initial ベルトに入れたアイテムの原本
 * @param current 今入っているアイテム
 */
public record ToolbeltContents(List<ItemStack> initial, List<ItemStack> current) {

    private static final ToolbeltContents EMPTY = new ToolbeltContents(List.of(), List.of());

    /** 書き出せないアイテムが1つあるだけで、全ベルトの保存が失敗しないようにする */
    private static final Encoder<ItemStack> ITEM_ENCODER = new Encoder<>() {
        @Override
        public <T> DataResult<T> encode(ItemStack stack, DynamicOps<T> ops, T prefix) {
            return DataResult.success(ItemStack.OPTIONAL_CODEC
                    .encode(stack, ops, prefix)
                    .resultOrPartial(err -> Const.LOGGER.error("Unwritable item in belt: {} ({})", stack, err))
                    .orElseGet(ops::emptyMap));
        }
    };

    public static final Codec<ToolbeltContents> CODEC = codec(Codec.of(ITEM_ENCODER, ItemStack.OPTIONAL_CODEC));

    /** 読めないアイテムを空として扱い、スロットの位置を保つCodec */
    public static final Codec<ToolbeltContents> LENIENT_CODEC = codec(Codec.of(ITEM_ENCODER, new Decoder<>() {
        @Override
        public <T> DataResult<Pair<ItemStack, T>> decode(DynamicOps<T> ops, T input) {
            return DataResult.success(ItemStack.OPTIONAL_CODEC
                    .decode(ops, input)
                    .resultOrPartial(err -> Const.LOGGER.error("Unreadable item in belt: {}", err))
                    .orElseGet(() -> Pair.of(ItemStack.EMPTY, input)));
        }
    }));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToolbeltContents> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(ToolbeltContents.CODEC);

    private static Codec<ToolbeltContents> codec(Codec<ItemStack> itemCodec) {
        return RecordCodecBuilder.create(instance -> instance.group(
                        itemCodec.listOf().fieldOf("initial").forGetter(ToolbeltContents::initial),
                        itemCodec.listOf().fieldOf("current").forGetter(ToolbeltContents::current))
                .apply(instance, ToolbeltContents::new));
    }

    public static ToolbeltContents create(int size) {
        return EMPTY.addSlot(size);
    }

    public int totalSize() {
        if (initial.size() != current.size())
            throw new IllegalStateException("The sizes of 'initial' and 'current' don't match!");
        return initial().size();
    }

    public ItemStack getInitial(int index) {
        return initial.get(index);
    }

    public ToolbeltContents withInitial(int index, ItemStack stack) {
        List<ItemStack> copy = new ArrayList<>(initial);
        copy.set(index, stack);
        return new ToolbeltContents(copy, current);
    }

    public ItemStack getCurrent(int index) {
        return current.get(index);
    }

    public ToolbeltContents withCurrent(int index, ItemStack stack) {
        List<ItemStack> copy = new ArrayList<>(current);
        copy.set(index, stack);
        return new ToolbeltContents(initial, copy);
    }

    /** @return 種類もデータも同じものが入っている最初の枠。なければ-1 */
    public int findCurrent(ItemStack stack) {
        return IntStream.range(0, totalSize())
                .filter(i -> ItemStack.isSameItemSameComponents(getCurrent(i), stack))
                .findFirst()
                .orElse(-1);
    }

    /** 予約を最後に見た状態に保つため、initialも更新する */
    public ToolbeltContents withTakenOut(int index) {
        return withInitial(index, getCurrent(index).copy()).withCurrent(index, ItemStack.EMPTY);
    }

    public ToolbeltContents withReturned(int index, ItemStack stack) {
        return withInitial(index, stack.copy()).withCurrent(index, stack.copy());
    }

    public ToolbeltContents addSlot(int n) {
        List<ItemStack> add = Collections.nCopies(n, ItemStack.EMPTY);
        List<ItemStack> ini = new ArrayList<>(initial);
        List<ItemStack> cur = new ArrayList<>(current);
        ini.addAll(add);
        cur.addAll(add);
        return new ToolbeltContents(ini, cur);
    }

    public boolean isEmpty() {
        for (int i = 0; i < totalSize(); i++) {
            if (!getInitial(i).isEmpty() || !getCurrent(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
