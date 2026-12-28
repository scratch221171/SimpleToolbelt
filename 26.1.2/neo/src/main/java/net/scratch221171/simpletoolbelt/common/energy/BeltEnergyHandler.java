package net.scratch221171.simpletoolbelt.common.energy;

import com.google.common.math.LongMath;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import net.scratch221171.simpletoolbelt.config.ServerConfig;

/** ベルト自体はFEを蓄えず、受け取った分をそのまま中のツールへ流す */
public final class BeltEnergyHandler implements EnergyHandler {
    /** ベルトを入れたバックパックが中にあると、同じベルトが再び呼ばれる */
    private static final ThreadLocal<Set<UUID>> BELTS_IN_USE = ThreadLocal.withInitial(HashSet::new);

    private static Function<UUID, Optional<ToolbeltContents>> clientContents = id -> Optional.empty();

    private final ItemAccess belt;

    public BeltEnergyHandler(ItemAccess belt) {
        this.belt = belt;
    }

    public static void setClientContents(Function<UUID, Optional<ToolbeltContents>> reader) {
        clientContents = reader;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) return 0;
        return useBeltOnce(id -> chargeToolsInSlotOrder(ToolbeltStorage.get(server), id, amount, transaction), 0);
    }

    private static int chargeToolsInSlotOrder(
            ToolbeltStorage storage, UUID id, int energy, TransactionContext transaction) {
        ToolbeltContents before = storage.getOrNull(id);
        if (before == null || !isChargingAllowed()) return 0;

        ToolbeltContents charged = before;
        int remaining = energy;
        for (int i = 0; i < before.totalSize() && remaining > 0; i++) {
            if (before.getCurrent(i).isEmpty()) continue;
            ItemAccess tool = ItemAccess.forStack(before.getCurrent(i).copy());
            EnergyHandler receiver = tool.getCapability(Capabilities.Energy.ITEM);
            if (receiver == null) continue;
            int inserted = receiver.insert(remaining, transaction);
            if (inserted <= 0) continue;
            remaining -= inserted;
            // ItemAccessが元のスタックを書き換えるのは確定後なので、途中の状態から作り直す
            charged = charged.withCurrent(i, tool.getResource().toStack(tool.getAmount()));
        }
        if (charged != before) BeltContentsJournal.of(storage, id).replace(charged, transaction);
        return energy - remaining;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public long getAmountAsLong() {
        return sumOfTools(EnergyHandler::getAmountAsLong);
    }

    @Override
    public long getCapacityAsLong() {
        return sumOfTools(EnergyHandler::getCapacityAsLong);
    }

    private long sumOfTools(ToLongFunction<EnergyHandler> amount) {
        return useBeltOnce(
                id -> readContents(id).stream()
                        .flatMap(contents -> contents.current().stream())
                        .filter(tool -> !tool.isEmpty())
                        .map(tool -> ItemAccess.forStack(tool.copy()).getCapability(Capabilities.Energy.ITEM))
                        .filter(Objects::nonNull)
                        .mapToLong(amount)
                        .reduce(0L, LongMath::saturatedAdd),
                0L);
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
        UUID id = belt.getResource().get(STDataComponents.BELT_ID.get());
        Set<UUID> beltsInUse = BELTS_IN_USE.get();
        if (id == null || !beltsInUse.add(id)) return otherwise;
        try {
            return action.apply(id);
        } finally {
            beltsInUse.remove(id);
        }
    }
}
