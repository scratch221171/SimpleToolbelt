package net.scratch221171.simpletoolbelt.common.storage;

import com.mojang.serialization.Dynamic;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.storage.LevelResource;
import net.scratch221171.simpletoolbelt.Const;

/** 1.21.1で保存されたベルトの中身を、現在のアイテム形式に変換して読む */
final class LegacyToolbeltData {
    private static final int DATA_VERSION_1_21_1 = 3955;

    private LegacyToolbeltData() {}

    static Path file(MinecraftServer server) {
        return server.getWorldPath(LevelResource.DATA).resolve(Const.MOD_ID + "_belts.dat");
    }

    static Optional<CompoundTag> read(MinecraftServer server) {
        Path file = file(server);
        if (!Files.exists(file)) return Optional.empty();
        try {
            CompoundTag root = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            CompoundTag data = root.getCompoundOrEmpty("data");
            upgradeItems(
                    data.getCompoundOrEmpty(ToolbeltStorage.TAG), NbtUtils.getDataVersion(root, DATA_VERSION_1_21_1));
            return Optional.of(data);
        } catch (IOException e) {
            Const.LOGGER.error("Failed to read legacy belt data from {}", file, e);
            return Optional.empty();
        }
    }

    private static void upgradeItems(CompoundTag belts, int savedVersion) {
        for (var belt : belts.entrySet()) {
            if (!(belt.getValue() instanceof CompoundTag contents)) continue;
            for (var slots : contents.entrySet()) {
                if (slots.getValue() instanceof ListTag stacks) {
                    stacks.replaceAll(stack -> upgradeItem(stack, savedVersion));
                }
            }
        }
    }

    private static Tag upgradeItem(Tag stack, int savedVersion) {
        if (stack instanceof CompoundTag compound && compound.isEmpty()) return stack;
        return DataFixers.getDataFixer()
                .update(
                        References.ITEM_STACK,
                        new Dynamic<>(NbtOps.INSTANCE, stack),
                        savedVersion,
                        SharedConstants.getCurrentVersion().dataVersion().version())
                .getValue();
    }
}
