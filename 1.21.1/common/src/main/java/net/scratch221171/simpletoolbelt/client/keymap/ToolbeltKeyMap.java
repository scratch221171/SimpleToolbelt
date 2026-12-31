package net.scratch221171.simpletoolbelt.client.keymap;

import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.platform.STPlatform;
import org.jspecify.annotations.Nullable;

/** ホットキーの割り当て。ワールド(サーバー)ごとに独立して保存する。 */
public final class ToolbeltKeyMap {
    public record SlotRef(UUID beltId, int slot) {
        public static final Codec<SlotRef> CODEC = RecordCodecBuilder.create(i -> i.group(
                        UUIDUtil.STRING_CODEC.fieldOf("belt").forGetter(SlotRef::beltId),
                        Codec.INT.fieldOf("slot").forGetter(SlotRef::slot))
                .apply(i, SlotRef::new));
    }

    /** ワールド別保存になる前の形式 */
    private static final Codec<Map<String, SlotRef>> LEGACY_CODEC = Codec.unboundedMap(Codec.STRING, SlotRef.CODEC);

    private static final Codec<Map<String, Map<String, SlotRef>>> CODEC =
            Codec.unboundedMap(Codec.STRING, LEGACY_CODEC);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, SlotRef> BINDINGS = new LinkedHashMap<>();
    /** 現在読み込んでいるワールド。未読み込みならnull */
    @Nullable private static String loadedWorld = null;

    private ToolbeltKeyMap() {}

    public static Optional<SlotRef> get(InputConstants.Key key) {
        ensureLoaded();
        return Optional.ofNullable(BINDINGS.get(key.getName()));
    }

    public static List<Map.Entry<InputConstants.Key, SlotRef>> entries() {
        ensureLoaded();
        return BINDINGS.entrySet().stream()
                .map(e -> Map.entry(InputConstants.getKey(e.getKey()), e.getValue()))
                .toList();
    }

    public static Optional<InputConstants.Key> getKey(UUID beltId, int slot) {
        ensureLoaded();
        SlotRef target = new SlotRef(beltId, slot);
        for (Map.Entry<String, SlotRef> e : BINDINGS.entrySet()) {
            if (e.getValue().equals(target)) {
                return Optional.of(InputConstants.getKey(e.getKey()));
            }
        }
        return Optional.empty();
    }

    public static void bind(InputConstants.Key key, UUID beltId, int slot) {
        ensureLoaded();
        SlotRef ref = new SlotRef(beltId, slot);
        BINDINGS.values().removeIf(ref::equals);
        BINDINGS.put(key.getName(), ref);
        save();
    }

    public static void unbind(UUID beltId, int slot) {
        ensureLoaded();
        if (BINDINGS.values().removeIf(new SlotRef(beltId, slot)::equals)) {
            save();
        }
    }

    /** ワールドの出入り時に呼び、次の参照で読み直させる */
    public static void unload() {
        BINDINGS.clear();
        loadedWorld = null;
    }

    @Nullable private static String currentWorld() {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer local = mc.getSingleplayerServer();
        if (local != null) {
            Path root = local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            return "world:" + root.getFileName();
        }
        ServerData server = mc.getCurrentServer();
        if (server == null) return null;
        // LANとRealmsはアドレスが毎回変わるため、名前で区別する
        if (server.isLan()) return "lan:" + server.name;
        if (server.isRealm()) return "realm:" + server.name;
        return "server:" + server.ip.toLowerCase(Locale.ROOT);
    }

    private static Path path() {
        return STPlatform.INSTANCE.configDirectory().resolve(Const.MOD_ID + "-keymaps.json");
    }

    private static Path legacyPath() {
        return STPlatform.INSTANCE.configDirectory().resolve(Const.MOD_ID + "-keymap.json");
    }

    private static void ensureLoaded() {
        if (loadedWorld != null) return;
        String world = currentWorld();
        if (world == null) return;
        loadedWorld = world;
        Map<String, SlotRef> saved = read(path(), CODEC).orElse(Map.of()).get(world);
        // 旧形式ではどのワールドの割り当てか分からないので、未保存のワールドにはそのまま引き継ぐ
        if (saved == null) saved = read(legacyPath(), LEGACY_CODEC).orElse(Map.of());
        saved.forEach((name, ref) -> {
            try {
                InputConstants.getKey(name);
                BINDINGS.put(name, ref);
            } catch (IllegalArgumentException e) {
                Const.LOGGER.warn("Ignoring unknown key in keymap: {}", name);
            }
        });
    }

    private static <T> Optional<T> read(Path p, Codec<T> codec) {
        if (!Files.exists(p)) return Optional.empty();
        return parse(p, codec).resultOrPartial(err -> Const.LOGGER.error("Failed to load keymap: {}", err));
    }

    private static <T> DataResult<T> parse(Path p, Codec<T> codec) {
        try (Reader r = Files.newBufferedReader(p)) {
            return codec.parse(JsonOps.INSTANCE, JsonParser.parseReader(r));
        } catch (IOException | JsonParseException e) {
            return DataResult.error(e::toString);
        }
    }

    /** 読めない部分は保存すると失われるので、元のファイルを残す。残せなければ例外を投げ、上書きさせない */
    private static void backUpIfUnreadable(Path p) throws IOException {
        if (!Files.exists(p) || parse(p, CODEC).error().isEmpty()) return;
        Path target = p.resolveSibling(Const.MOD_ID + "-keymaps_backup_" + System.currentTimeMillis() + ".json");
        Files.copy(p, target);
        Const.LOGGER.warn("Some hotkeys could not be read. The original file was saved to {}", target);
    }

    private static void save() {
        if (loadedWorld == null) return;
        try {
            backUpIfUnreadable(path());
            Map<String, Map<String, SlotRef>> all =
                    new LinkedHashMap<>(read(path(), CODEC).orElse(Map.of()));
            all.put(loadedWorld, BINDINGS);
            JsonElement json = CODEC.encodeStart(JsonOps.INSTANCE, all).getOrThrow();
            Path tmp = path().resolveSibling(path().getFileName() + ".tmp");
            Files.writeString(tmp, GSON.toJson(json));
            Files.move(tmp, path(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Const.LOGGER.error("Failed to save keymap", e);
        }
    }
}
