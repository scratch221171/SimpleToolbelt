package net.scratch221171.simpletoolbelt.common.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.STItemData;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.menu.ToolbeltMenu;
import net.scratch221171.simpletoolbelt.common.network.SyncBeltContentsPayload;
import net.scratch221171.simpletoolbelt.config.ServerConfig;
import net.scratch221171.simpletoolbelt.platform.STPlatform;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ToolbeltStorage extends SavedData {
    private static final String TAG = "belts";
    /** 1.21.1以降はアイテムの保存形式が異なる。同じ名前だと、そちらで開いた時に中身の情報が失われる */
    private static final String NAME = Const.MOD_ID + "_" + TAG + "_nbt";

    private final Map<UUID, ToolbeltContents> belts = new HashMap<>();

    public static ToolbeltStorage get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(tag -> load(server, tag), ToolbeltStorage::new, NAME);
    }

    @Nullable public ToolbeltContents getOrNull(UUID id) {
        return belts.get(id);
    }

    public void set(UUID id, ToolbeltContents contents) {
        belts.put(id, contents);
        setDirty();
    }

    public static void update(ServerPlayer player, UUID id, ToolbeltContents contents) {
        get(player.server).set(id, contents);
        SyncBeltContentsPayload payload = new SyncBeltContentsPayload(id, contents);
        STPlatform.INSTANCE.sendToPlayer(player, payload);
        for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
            if (other != player
                    && other.containerMenu instanceof ToolbeltMenu menu
                    && menu.getBeltId().equals(id)) {
                STPlatform.INSTANCE.sendToPlayer(other, payload);
            }
        }
    }

    public ToolbeltContents getOrInit(UUID id, int slots) {
        ToolbeltContents contents = belts.get(id);
        if (contents == null || contents.totalSize() < slots) {
            contents =
                    contents == null ? ToolbeltContents.create(slots) : contents.addSlot(slots - contents.totalSize());
            set(id, contents);
        }
        return contents;
    }

    public ToolbeltContents resolve(ServerPlayer player, UUID id, ItemStack stack) {
        ToolbeltContents before = belts.get(id);
        int requiredSize = ToolbeltItem.getRequiredSize(stack);
        if (before != null) {
            // ページサイズの異なるベルトから引き継いだ場合に、半端なページができないよう切り上げる
            int pageSize = ToolbeltItem.getPageSize(stack);
            requiredSize = Math.max(requiredSize, Mth.positiveCeilDiv(before.totalSize(), pageSize) * pageSize);
        }
        ToolbeltContents updated = getOrInit(id, requiredSize);
        int extra = Math.min(
                ToolbeltItem.getExtraPages(stack, updated.totalSize()), ServerConfig.Item.MAX_EXTRA_PAGES.getAsInt());
        if (extra > 0) STItemData.setExtraPages(stack, extra);
        if (updated != before) {
            STPlatform.INSTANCE.sendToPlayer(player, new SyncBeltContentsPayload(id, updated));
        }
        return updated;
    }

    /** 初回使用時にUUIDを初期化　ServerOnly */
    public UUID ensureId(ServerPlayer player, ItemStack stack) {
        UUID id = STItemData.getBeltId(stack).orElseGet(() -> {
            UUID created = UUID.randomUUID();
            STItemData.setBeltId(stack, created);
            return created;
        });
        resolve(player, id, stack);
        return id;
    }

    public Set<UUID> getIds() {
        return Collections.unmodifiableSet(belts.keySet());
    }

    @Override
    public @NonNull CompoundTag save(CompoundTag tag) {
        CompoundTag saved = new CompoundTag();
        belts.forEach((id, contents) -> {
            if (!contents.isEmpty()) saved.put(id.toString(), contents.save());
        });
        tag.put(TAG, saved);
        return tag;
    }

    private static ToolbeltStorage load(MinecraftServer server, CompoundTag tag) {
        ToolbeltStorage storage = new ToolbeltStorage();
        CompoundTag saved = tag.getCompound(TAG);
        AtomicBoolean unreadable = new AtomicBoolean();
        for (String key : saved.getAllKeys()) {
            try {
                UUID id = UUID.fromString(key);
                storage.belts.put(id, ToolbeltContents.load(saved.getCompound(key), item -> {
                    Const.LOGGER.error("Unreadable item in belt {}: {}", id, item);
                    unreadable.set(true);
                }));
            } catch (IllegalArgumentException e) {
                Const.LOGGER.error("Ignoring belt with invalid UUID: {}", key);
                unreadable.set(true);
            }
        }
        if (unreadable.get()) {
            // 削除されたmodのアイテムなど。元データを残した上で、読めないスロットだけを空にする
            backup(server);
            storage.setDirty();
        }
        return storage;
    }

    private static void backup(MinecraftServer server) {
        Path dir = server.getWorldPath(LevelResource.ROOT).resolve("data");
        Path target = dir.resolve(NAME + "_backup_" + System.currentTimeMillis() + ".dat");
        try {
            Files.copy(dir.resolve(NAME + ".dat"), target);
            Const.LOGGER.warn("Some belt items could not be read. The original data was saved to {}", target);
        } catch (IOException e) {
            Const.LOGGER.error("Failed to back up belt data to {}", target, e);
        }
    }
}
