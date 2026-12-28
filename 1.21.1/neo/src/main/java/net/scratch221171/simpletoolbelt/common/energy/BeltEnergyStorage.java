package net.scratch221171.simpletoolbelt.common.energy;

import com.google.common.primitives.Ints;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import java.util.stream.Stream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import net.scratch221171.simpletoolbelt.config.ServerConfig;

/** ベルト自体はFEを蓄えず、受け取った分をそのまま中のツールへ流す */
public final class BeltEnergyStorage implements IEnergyStorage {
    /** ベルトを入れたバックパックが中にあると、同じベルトが再び呼ばれる */
    private static final ThreadLocal<Set<UUID>> BELTS_IN_USE = ThreadLocal.withInitial(HashSet::new);

    private static Function<UUID, Optional<ToolbeltContents>> clientContents = id -> Optional.empty();

    private final ItemStack belt;

    public BeltEnergyStorage(ItemStack belt) {
        this.belt = belt;
    }

    public static void setClientContents(Function<UUID, Optional<ToolbeltContents>> reader) {
        clientContents = reader;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (maxReceive <= 0 || server == null || !server.isSameThread()) return 0;
        return useBeltOnce(id -> chargeToolsInSlotOrder(ToolbeltStorage.get(server), id, maxReceive, simulate), 0);
    }

    private static int chargeToolsInSlotOrder(ToolbeltStorage storage, UUID id, int energy, boolean simulate) {
        ToolbeltContents before = storage.getOrNull(id);
        if (before == null || !isChargingAllowed()) return 0;

        ToolbeltContents charged = before;
        int remaining = energy;
        for (int i = 0; i < before.totalSize() && remaining > 0; i++) {
            ItemStack tool = before.getCurrent(i).copy();
            int received = receive(tool, remaining, simulate);
            if (received <= 0) continue;
            remaining -= received;
            charged = charged.withCurrent(i, tool);
        }
        if (!simulate && charged != before) storage.set(id, charged);
        return energy - remaining;
    }

    private static int receive(ItemStack tool, int energy, boolean simulate) {
        return getReceiver(tool)
                .map(receiver -> receiver.receiveEnergy(energy, simulate))
                .orElse(0);
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return sumOfReceivers(IEnergyStorage::getEnergyStored);
    }

    @Override
    public int getMaxEnergyStored() {
        return sumOfReceivers(IEnergyStorage::getMaxEnergyStored);
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return useBeltOnce(id -> receivers(id).findAny().isPresent() && isChargingAllowed(), false);
    }

    private int sumOfReceivers(ToLongFunction<IEnergyStorage> amount) {
        return useBeltOnce(
                id -> Ints.saturatedCast(receivers(id).mapToLong(amount).sum()), 0);
    }

    private static Stream<IEnergyStorage> receivers(UUID id) {
        return readContents(id).stream()
                .flatMap(contents -> contents.current().stream())
                .flatMap(tool -> getReceiver(tool).stream());
    }

    private static Optional<IEnergyStorage> getReceiver(ItemStack tool) {
        return Optional.ofNullable(tool.getCapability(Capabilities.EnergyStorage.ITEM))
                .filter(IEnergyStorage::canReceive);
    }

    private static Optional<ToolbeltContents> readContents(UUID id) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread()
                ? Optional.ofNullable(ToolbeltStorage.get(server).getOrNull(id))
                : clientContents.apply(id);
    }

    private static boolean isChargingAllowed() {
        return ServerConfig.Item.ALLOW_ENERGY_CHARGING.getAsBoolean();
    }

    private <T> T useBeltOnce(Function<UUID, T> action, T otherwise) {
        UUID id = belt.get(STDataComponents.BELT_ID.get());
        Set<UUID> beltsInUse = BELTS_IN_USE.get();
        if (id == null || !beltsInUse.add(id)) return otherwise;
        try {
            return action.apply(id);
        } finally {
            beltsInUse.remove(id);
        }
    }
}
