package net.scratch221171.simpletoolbelt.platform;

import com.mojang.serialization.Codec;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.FabricToolbeltItem;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.compat.trinkets.STTrinketsHelper;
import org.jspecify.annotations.Nullable;

public final class FabricPlatform implements STPlatform {
    private static final AttachmentType<Boolean> AUTO_TOOL_SWITCH = AttachmentRegistry.create(
            STUtils.id(Const.ID.Attachment.AUTO_TOOL_SWITCH),
            builder -> builder.persistent(Codec.BOOL).copyOnDeath());

    private static BooleanSupplier shiftKeyState = () -> false;

    /** 保存済みの値を読めるよう、ワールドを開く前に登録する */
    public static void registerAttachments() {}

    public static void setShiftKeyState(BooleanSupplier state) {
        shiftKeyState = state;
    }

    @Override
    public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        T value = Registry.register(registry, STUtils.id(name), factory.get());
        return () -> value;
    }

    @Override
    public ToolbeltItem createToolbeltItem(Item.Properties properties) {
        return new FabricToolbeltItem(properties);
    }

    @Override
    public <M extends AbstractContainerMenu, D> MenuType<M> createMenuType(
            MenuFactory<M, D> factory, StreamCodec<? super RegistryFriendlyByteBuf, D> openDataCodec) {
        return new ExtendedScreenHandlerType<>(factory::create, openDataCodec);
    }

    @Override
    public <D> void openMenu(
            ServerPlayer player,
            MenuProvider provider,
            D openData,
            StreamCodec<? super RegistryFriendlyByteBuf, D> openDataCodec) {
        player.openMenu(new ExtendedScreenHandlerFactory<D>() {
            @Override
            public D getScreenOpeningData(ServerPlayer player) {
                return openData;
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
                return provider.createMenu(containerId, inventory, player);
            }
        });
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    public Optional<ItemStack> findBeltInAccessorySlots(Player player, Predicate<ItemStack> filter) {
        return FabricLoader.getInstance().isModLoaded("trinkets")
                ? STTrinketsHelper.findBelt(player, filter)
                : Optional.empty();
    }

    @Override
    public boolean isAutoSwitchEnabled(Player player) {
        return player.getAttachedOrElse(AUTO_TOOL_SWITCH, false);
    }

    @Override
    public void setAutoSwitchEnabled(Player player, boolean enabled) {
        player.setAttached(AUTO_TOOL_SWITCH, enabled);
    }

    @Override
    public boolean isShiftDown(TooltipFlag tooltipFlag) {
        return shiftKeyState.getAsBoolean();
    }

    @Override
    public float getXpRepairRatio(ItemStack stack) {
        return 1;
    }

    /** Fabricには標準のエネルギーAPIがない */
    @Override
    public Optional<EnergyAmount> getEnergy(ItemStack stack) {
        return Optional.empty();
    }

    @Override
    public Path configDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
