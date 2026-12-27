package net.scratch221171.simpletoolbelt.common.item;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;

public final class STItemData {
    private STItemData() {}

    public static Optional<UUID> getBeltId(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.hasUUID(Const.ID.DataComponent.BELT_ID)
                ? Optional.of(tag.getUUID(Const.ID.DataComponent.BELT_ID))
                : Optional.empty();
    }

    public static void setBeltId(ItemStack stack, UUID id) {
        stack.getOrCreateTag().putUUID(Const.ID.DataComponent.BELT_ID, id);
    }

    public static int getExtraPages(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.max(0, tag.getInt(Const.ID.DataComponent.EXTRA_PAGES));
    }

    public static void setExtraPages(ItemStack stack, int pages) {
        stack.getOrCreateTag().putInt(Const.ID.DataComponent.EXTRA_PAGES, pages);
    }

    public static ItemStack getWrappedItem(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(Const.ID.DataComponent.WRAPPED_ITEM, Tag.TAG_COMPOUND)
                ? ItemStack.of(tag.getCompound(Const.ID.DataComponent.WRAPPED_ITEM))
                : ItemStack.EMPTY;
    }

    public static void setWrappedItem(ItemStack stack, ItemStack wrapped) {
        if (wrapped.isEmpty()) {
            stack.removeTagKey(Const.ID.DataComponent.WRAPPED_ITEM);
        } else {
            stack.getOrCreateTag()
                    .put(
                            Const.ID.DataComponent.WRAPPED_ITEM,
                            wrapped.copyWithCount(1).save(new CompoundTag()));
        }
    }
}
