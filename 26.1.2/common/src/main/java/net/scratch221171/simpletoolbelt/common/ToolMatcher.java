package net.scratch221171.simpletoolbelt.common;

import java.util.Objects;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NumericTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;

/** 取り出したアイテムと、それを戻す枠との対応付け */
public final class ToolMatcher {
    private ToolMatcher() {}

    public static boolean canReturn(ItemStack reservation, ItemStack stack) {
        if (reservation.isEmpty() || !ItemStack.isSameItem(reservation, stack)) return false;
        if (stack.getMaxStackSize() > 1) return ItemStack.isSameItemSameComponents(reservation, stack);
        return Stream.of(
                        DataComponents.CUSTOM_NAME,
                        DataComponents.POTION_CONTENTS,
                        DataComponents.STORED_ENCHANTMENTS,
                        STDataComponents.WRAPPED_ITEM.get())
                .allMatch(type -> Objects.equals(reservation.get(type), stack.get(type)));
    }

    /** @return 戻せる空き枠のうち、最も似ているもの。なければ-1 */
    public static int findReturnSlot(ToolbeltContents contents, ItemStack stack) {
        return fewestDifferences(
                vacantSlotsFor(contents, stack), slot -> countDifferences(contents.getInitial(slot), stack));
    }

    /** @return referenceの代わりになるもののうち、最も似ているものの番号。同数なら先のもの。なければ-1 */
    public static int findMostSimilar(ItemStack reference, IntStream candidates, IntFunction<ItemStack> stackAt) {
        return fewestDifferences(
                candidates.filter(i -> canReturn(reference, stackAt.apply(i))),
                i -> countDifferences(reference, stackAt.apply(i)));
    }

    /** 空き枠slotに戻るアイテムか。ほかの空き枠のほうが似ているなら、そちらのものとみなす */
    public static boolean belongsTo(ToolbeltContents contents, int slot, ItemStack stack) {
        if (!canReturn(contents.getInitial(slot), stack)) return false;
        int[] others =
                vacantSlotsFor(contents, stack).filter(other -> other != slot).toArray();
        if (others.length == 0) return true;

        int differences = countDifferences(contents.getInitial(slot), stack);
        return IntStream.of(others)
                .noneMatch(other -> countDifferences(contents.getInitial(other), stack) < differences);
    }

    /** 取り出したアイテムを探す範囲 */
    public static IntStream searchedSlots() {
        return IntStream.concat(IntStream.range(0, Inventory.INVENTORY_SIZE), IntStream.of(Inventory.SLOT_OFFHAND));
    }

    /** @return 空き枠slotに戻るアイテムのうち、最も似ているものの位置。同数なら手持ちを優先する。なければ-1 */
    public static int findItemFor(ToolbeltContents contents, int slot, Inventory inventory) {
        return findItemFor(contents, slot, inventory, inventory.getSelectedSlot());
    }

    /** @param preferredSlot 同じくらい似ているものがほかにもあるとき、優先する位置 */
    public static int findItemFor(ToolbeltContents contents, int slot, Inventory inventory, int preferredSlot) {
        IntStream candidates =
                IntStream.concat(IntStream.of(preferredSlot, inventory.getSelectedSlot()), searchedSlots());
        return fewestDifferences(
                candidates.distinct().filter(i -> belongsTo(contents, slot, inventory.getItem(i))),
                i -> countDifferences(contents.getInitial(slot), inventory.getItem(i)));
    }

    private static IntStream vacantSlotsFor(ToolbeltContents contents, ItemStack stack) {
        return IntStream.range(0, contents.totalSize())
                .filter(slot -> contents.getCurrent(slot).isEmpty() && canReturn(contents.getInitial(slot), stack));
    }

    private static int fewestDifferences(IntStream candidates, IntUnaryOperator differencesOf) {
        int[] indices = candidates.toArray();
        if (indices.length == 0) return -1;
        if (indices.length == 1) return indices[0];

        int best = -1;
        int fewest = Integer.MAX_VALUE;
        for (int index : indices) {
            int differences = differencesOf.applyAsInt(index);
            if (differences < fewest) {
                best = index;
                fewest = differences;
            }
        }
        return best;
    }

    private static int countDifferences(ItemStack reservation, ItemStack stack) {
        return (int) Stream.concat(changedTypes(reservation), changedTypes(stack))
                .distinct()
                .filter(type -> isDifferent(type, reservation, stack))
                .count();
    }

    private static Stream<DataComponentType<?>> changedTypes(ItemStack stack) {
        return stack.getComponentsPatch().entrySet().stream().map(entry -> entry.getKey());
    }

    private static <T> boolean isDifferent(DataComponentType<T> type, ItemStack reservation, ItemStack stack) {
        if (type.isTransient()) return false;
        T reserved = reservation.get(type);
        T actual = stack.get(type);
        return !Objects.equals(reserved, actual) && !isNumeric(type, reserved) && !isNumeric(type, actual);
    }

    /** 耐久値やFEのように、使うだけで変わる値の多くは数値で保存される */
    private static <T> boolean isNumeric(DataComponentType<T> type, T value) {
        return value != null
                && type.codecOrThrow()
                        .encodeStart(NbtOps.INSTANCE, value)
                        .result()
                        .filter(NumericTag.class::isInstance)
                        .isPresent();
    }
}
