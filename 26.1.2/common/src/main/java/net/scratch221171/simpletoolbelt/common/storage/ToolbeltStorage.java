package net.scratch221171.simpletoolbelt.common.storage;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.menu.ToolbeltMenu;
import net.scratch221171.simpletoolbelt.common.network.SyncBeltContentsPayload;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.config.ServerConfig;
import net.scratch221171.simpletoolbelt.platform.STPlatform;
import org.jspecify.annotations.Nullable;

public class ToolbeltStorage extends SavedData {
    static final String TAG = "belts";
    private static final Identifier ID = STUtils.id(TAG);
    private static final Codec<Map<UUID, ToolbeltContents>> BELTS_CODEC =
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, ToolbeltContents.CODEC);
    private static final Codec<Map<UUID, ToolbeltContents>> LENIENT_BELTS_CODEC =
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, ToolbeltContents.LENIENT_CODEC);

    private final Map<UUID, ToolbeltContents> belts = new HashMap<>();

    public static ToolbeltStorage get(ServerPlayer player) {
        return get(player.level().getServer());
    }

    public static ToolbeltStorage get(MinecraftServer server) {
        return server.getDataStorage()
                .computeIfAbsent(new SavedDataType<>(ID, () -> loadLegacy(server), codec(server), null));
    }

    @Nullable public ToolbeltContents getOrNull(UUID id) {
        return belts.get(id);
    }

    public void set(UUID id, ToolbeltContents contents) {
        setWithoutMarkingDirty(id, contents);
        setDirty();
    }

    /** 取り消される可能性がある変更に使う。確定したら{@link #setDirty}を呼ぶこと */
    public void setWithoutMarkingDirty(UUID id, ToolbeltContents contents) {
        belts.put(id, contents);
    }

    public static void update(ServerPlayer player, UUID id, ToolbeltContents contents) {
        get(player.level().getServer()).set(id, contents);
        SyncBeltContentsPayload payload = new SyncBeltContentsPayload(id, contents);
        STPlatform.INSTANCE.sendToPlayer(player, payload);
        for (ServerPlayer other : player.level().getServer().getPlayerList().getPlayers()) {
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
            requiredSize = Math.max(requiredSize, Math.ceilDiv(before.totalSize(), pageSize) * pageSize);
        }
        ToolbeltContents updated = getOrInit(id, requiredSize);
        int extra = Math.min(
                ToolbeltItem.getExtraPages(stack, updated.totalSize()), ServerConfig.Item.MAX_EXTRA_PAGES.getAsInt());
        if (extra > 0) stack.set(STDataComponents.EXTRA_PAGES.get(), extra);
        if (updated != before) {
            STPlatform.INSTANCE.sendToPlayer(player, new SyncBeltContentsPayload(id, updated));
        }
        return updated;
    }

    /** 初回使用時にUUIDを初期化　ServerOnly */
    public UUID ensureId(ServerPlayer player, ItemStack stack) {
        UUID id = stack.get(STDataComponents.BELT_ID.get());
        if (id == null) {
            id = UUID.randomUUID();
            stack.set(STDataComponents.BELT_ID.get(), id);
        }
        resolve(player, id, stack);
        return id;
    }

    public Set<UUID> getIds() {
        return Collections.unmodifiableSet(belts.keySet());
    }

    private static Codec<ToolbeltStorage> codec(MinecraftServer server) {
        return Codec.of(
                new Encoder<>() {
                    @Override
                    public <T> DataResult<T> encode(ToolbeltStorage storage, DynamicOps<T> ops, T prefix) {
                        Map<UUID, ToolbeltContents> toSave = new HashMap<>(storage.belts);
                        toSave.values().removeIf(ToolbeltContents::isEmpty);
                        return BELTS_CODEC.fieldOf(TAG).codec().encode(toSave, ops, prefix);
                    }
                },
                new Decoder<>() {
                    @Override
                    public <T> DataResult<Pair<ToolbeltStorage, T>> decode(DynamicOps<T> ops, T input) {
                        Path file = ID.withSuffix(".dat").resolveAgainst(server.getWorldPath(LevelResource.DATA));
                        return DataResult.success(Pair.of(load(new Dynamic<>(ops, input), file), input));
                    }
                });
    }

    private static <T> ToolbeltStorage load(Dynamic<T> data, Path file) {
        ToolbeltStorage storage = new ToolbeltStorage();
        Optional<Dynamic<T>> belts = data.get(TAG).result();
        if (belts.isEmpty()) return storage;

        DataResult<Map<UUID, ToolbeltContents>> result = BELTS_CODEC.parse(belts.get());
        if (result.isError()) {
            // 削除されたmodのアイテムなど。元データを残した上で、読めないスロットだけを空にする
            backup(file);
            result = LENIENT_BELTS_CODEC.parse(belts.get());
            storage.setDirty();
        }
        result.resultOrPartial(err -> Const.LOGGER.error("Failed to load belts: {}", err))
                .ifPresent(storage.belts::putAll);
        return storage;
    }

    private static ToolbeltStorage loadLegacy(MinecraftServer server) {
        return LegacyToolbeltData.read(server)
                .map(data -> load(
                        new Dynamic<>(server.registryAccess().createSerializationContext(NbtOps.INSTANCE), data),
                        LegacyToolbeltData.file(server)))
                .orElseGet(ToolbeltStorage::new);
    }

    private static void backup(Path file) {
        String name = file.getFileName().toString().replace(".dat", "");
        Path target = file.resolveSibling(name + "_backup_" + System.currentTimeMillis() + ".dat");
        try {
            Files.copy(file, target);
            Const.LOGGER.warn("Some belt items could not be read. The original data was saved to {}", target);
        } catch (IOException e) {
            Const.LOGGER.error("Failed to back up belt data to {}", target, e);
        }
    }
}
