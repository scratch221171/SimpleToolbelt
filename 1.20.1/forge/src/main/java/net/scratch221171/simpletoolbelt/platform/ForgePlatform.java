package net.scratch221171.simpletoolbelt.platform;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.ForgeToolbeltItem;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.STPayload;
import net.scratch221171.simpletoolbelt.compat.curios.STCuriosHelper;
import net.scratch221171.simpletoolbelt.network.ForgeNetwork;

public final class ForgePlatform implements STPlatform {
    private static final Map<ResourceKey<?>, DeferredRegister<?>> REGISTRARS = new HashMap<>();
    private static final String AUTO_TOOL_SWITCH = Const.MOD_ID + ":" + Const.ID.Attachment.AUTO_TOOL_SWITCH;

    private static BooleanSupplier shiftKeyState = () -> false;

    public static void registerAll(IEventBus modEventBus) {
        REGISTRARS.values().forEach(registrar -> registrar.register(modEventBus));
    }

    public static void setShiftKeyState(BooleanSupplier state) {
        shiftKeyState = state;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        DeferredRegister<R> registrar = (DeferredRegister<R>) REGISTRARS.computeIfAbsent(
                registry.key(), key -> DeferredRegister.create(registry.key(), Const.MOD_ID));
        return registrar.register(name, factory);
    }

    @Override
    public ToolbeltItem createToolbeltItem(Item.Properties properties) {
        return new ForgeToolbeltItem(properties);
    }

    @Override
    public <M extends AbstractContainerMenu> MenuType<M> createMenuType(MenuFactory<M> factory) {
        return IForgeMenuType.create(factory::create);
    }

    @Override
    public void openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> openDataWriter) {
        NetworkHooks.openScreen(player, provider, openDataWriter);
    }

    @Override
    public EnchantmentCategory createEnchantmentCategory(String name, Predicate<Item> supportedItems) {
        return EnchantmentCategory.create(name, supportedItems);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, STPayload payload) {
        ForgeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    @Override
    public Optional<ItemStack> findBeltInAccessorySlots(Player player, Predicate<ItemStack> filter) {
        return ModList.get().isLoaded("curios") ? STCuriosHelper.findBelt(player, filter) : Optional.empty();
    }

    @Override
    public boolean isAutoSwitchEnabled(Player player) {
        return dataKeptOnDeath(player).getBoolean(AUTO_TOOL_SWITCH);
    }

    @Override
    public void setAutoSwitchEnabled(Player player, boolean enabled) {
        CompoundTag data = dataKeptOnDeath(player);
        data.putBoolean(AUTO_TOOL_SWITCH, enabled);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
    }

    private static CompoundTag dataKeptOnDeath(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    @Override
    public boolean isShiftDown(TooltipFlag tooltipFlag) {
        return shiftKeyState.getAsBoolean();
    }

    @Override
    public float getXpRepairRatio(ItemStack stack) {
        return stack.getXpRepairRatio();
    }

    @Override
    public Optional<EnergyAmount> getEnergy(ItemStack stack) {
        return stack.getCapability(ForgeCapabilities.ENERGY)
                .resolve()
                .map(energy -> new EnergyAmount(energy.getEnergyStored(), energy.getMaxEnergyStored()))
                .filter(energy -> energy.capacity() > 0);
    }

    @Override
    public Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
