package net.scratch221171.simpletoolbelt.common.energy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;

/** 取り消しを正しい順に行うため、同じUUIDのベルトは1つのジャーナルを共有する */
public final class BeltContentsJournal extends SnapshotJournal<ToolbeltContents> {
    private static final Map<UUID, BeltContentsJournal> JOURNALS = new HashMap<>();

    private final ToolbeltStorage storage;
    private final UUID beltId;

    private BeltContentsJournal(ToolbeltStorage storage, UUID beltId) {
        this.storage = storage;
        this.beltId = beltId;
    }

    static BeltContentsJournal of(ToolbeltStorage storage, UUID beltId) {
        return JOURNALS.computeIfAbsent(beltId, id -> new BeltContentsJournal(storage, id));
    }

    public static void clearAll() {
        JOURNALS.clear();
    }

    void replace(ToolbeltContents contents, TransactionContext transaction) {
        updateSnapshots(transaction);
        storage.setWithoutMarkingDirty(beltId, contents);
    }

    @Override
    protected ToolbeltContents createSnapshot() {
        return storage.getOrNull(beltId);
    }

    @Override
    protected void revertToSnapshot(ToolbeltContents snapshot) {
        storage.setWithoutMarkingDirty(beltId, snapshot);
    }

    @Override
    protected void onRootCommit(ToolbeltContents originalState) {
        storage.setDirty();
    }
}
