package net.scratch221171.simpletoolbelt.common.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Toolbeltの中身を管理するためのレコード
 *
 * @param initial ベルトに入れたアイテムの原本
 * @param current 今入っているアイテム
 */
public record ToolbeltContents(List<ItemStack> initial, List<ItemStack> current) {
    private static final ToolbeltContents EMPTY = new ToolbeltContents(List.of(), List.of());
    private static final String INITIAL = "initial";
    private static final String CURRENT = "current";

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.put(INITIAL, saveItems(initial));
        tag.put(CURRENT, saveItems(current));
        return tag;
    }

    /** 読めないアイテムは空として扱い、スロットの位置を保つ */
    public static ToolbeltContents load(CompoundTag tag, Consumer<CompoundTag> onUnreadableItem) {
        return new ToolbeltContents(
                loadItems(tag.getList(INITIAL, Tag.TAG_COMPOUND), onUnreadableItem),
                loadItems(tag.getList(CURRENT, Tag.TAG_COMPOUND), onUnreadableItem));
    }

    private static ListTag saveItems(List<ItemStack> stacks) {
        ListTag list = new ListTag();
        // ItemStack.CODECはForgeのCapabilityを保存しない
        stacks.forEach(stack -> list.add(stack.isEmpty() ? new CompoundTag() : stack.save(new CompoundTag())));
        return list;
    }

    private static List<ItemStack> loadItems(ListTag list, Consumer<CompoundTag> onUnreadableItem) {
        List<ItemStack> stacks = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            ItemStack stack = tag.isEmpty() || !isRegisteredItem(tag) ? ItemStack.EMPTY : ItemStack.of(tag);
            if (stack.isEmpty() && !tag.isEmpty()) onUnreadableItem.accept(tag);
            stacks.add(stack);
        }
        return stacks;
    }

    private static boolean isRegisteredItem(CompoundTag tag) {
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("id"));
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeCollection(initial, FriendlyByteBuf::writeItem);
        buffer.writeCollection(current, FriendlyByteBuf::writeItem);
    }

    public static ToolbeltContents read(FriendlyByteBuf buffer) {
        return new ToolbeltContents(
                buffer.readList(FriendlyByteBuf::readItem), buffer.readList(FriendlyByteBuf::readItem));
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
                .filter(i -> ItemStack.isSameItemSameTags(getCurrent(i), stack))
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
