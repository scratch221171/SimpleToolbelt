package net.scratch221171.simpletoolbelt.platform;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.NeoToolbeltItem;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.registry.STAttachments;
import net.scratch221171.simpletoolbelt.compat.curios.STCuriosHelper;

public final class NeoPlatform implements STPlatform {
    private static final Map<ResourceKey<?>, DeferredRegister<?>> REGISTRARS = new HashMap<>();

    public static void registerAll(IEventBus modEventBus) {
        REGISTRARS.values().forEach(registrar -> registrar.register(modEventBus));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        DeferredRegister<R> registrar = (DeferredRegister<R>)
                REGISTRARS.computeIfAbsent(registry.key(), key -> DeferredRegister.create(registry, Const.MOD_ID));
        return registrar.register(name, factory);
    }

    @Override
    public ToolbeltItem createToolbeltItem(Item.Properties properties) {
        return new NeoToolbeltItem(properties);
    }

    @Override
    public <M extends AbstractContainerMenu, D> MenuType<M> createMenuType(
            MenuFactory<M, D> factory, StreamCodec<? super RegistryFriendlyByteBuf, D> openDataCodec) {
        return IMenuTypeExtension.create((containerId, inventory, buffer) ->
                factory.create(containerId, inventory, openDataCodec.decode(buffer)));
    }

    @Override
    public <D> void openMenu(
            ServerPlayer player,
            MenuProvider provider,
            D openData,
            StreamCodec<? super RegistryFriendlyByteBuf, D> openDataCodec) {
        player.openMenu(provider, buffer -> openDataCodec.encode(buffer, openData));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public Optional<ItemStack> findBeltInAccessorySlots(Player player, Predicate<ItemStack> filter) {
        return ModList.get().isLoaded("curios") ? STCuriosHelper.findBelt(player, filter) : Optional.empty();
    }

    @Override
    public boolean isAutoSwitchEnabled(Player player) {
        return player.getData(STAttachments.AUTO_TOOL_SWITCH);
    }

    @Override
    public void setAutoSwitchEnabled(Player player, boolean enabled) {
        player.setData(STAttachments.AUTO_TOOL_SWITCH, enabled);
    }

    @Override
    public boolean isShiftDown(TooltipFlag tooltipFlag) {
        return tooltipFlag.hasShiftDown();
    }

    @Override
    public float getXpRepairRatio(ItemStack stack) {
        return stack.getXpRepairRatio();
    }

    @Override
    public Optional<EnergyAmount> getEnergy(ItemStack stack) {
        return Optional.ofNullable(ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM))
                .map(energy -> new EnergyAmount(energy.getAmountAsLong(), energy.getCapacityAsLong()))
                .filter(energy -> energy.capacity() > 0);
    }

    @Override
    public Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
