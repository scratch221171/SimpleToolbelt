package net.scratch221171.simpletoolbelt.platform;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.STPayload;

public interface STPlatform {
    STPlatform INSTANCE = ServiceLookup.find(STPlatform.class);

    <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory);

    ToolbeltItem createToolbeltItem(Item.Properties properties);

    <M extends AbstractContainerMenu> MenuType<M> createMenuType(MenuFactory<M> factory);

    void openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> openDataWriter);

    EnchantmentCategory createEnchantmentCategory(String name, Predicate<Item> supportedItems);

    void sendToPlayer(ServerPlayer player, STPayload payload);

    Optional<ItemStack> findBeltInAccessorySlots(Player player, Predicate<ItemStack> filter);

    boolean isAutoSwitchEnabled(Player player);

    void setAutoSwitchEnabled(Player player, boolean enabled);

    boolean isShiftDown(TooltipFlag tooltipFlag);

    float getXpRepairRatio(ItemStack stack);

    /** FEを蓄えられないスタックでは空 */
    Optional<EnergyAmount> getEnergy(ItemStack stack);

    Path configDirectory();

    @FunctionalInterface
    interface MenuFactory<M extends AbstractContainerMenu> {
        M create(int containerId, Inventory inventory, FriendlyByteBuf openData);
    }
}
