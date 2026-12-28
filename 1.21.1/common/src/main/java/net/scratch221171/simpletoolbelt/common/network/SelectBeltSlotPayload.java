package net.scratch221171.simpletoolbelt.common.network;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.jspecify.annotations.NonNull;

// C2S
public record SelectBeltSlotPayload(UUID uuid, int slot) implements CustomPacketPayload {

    public static final int STOW_INDEX = -1;

    public static final Type<SelectBeltSlotPayload> TYPE = new Type<>(STUtils.id(Const.ID.Payload.SELECT_BELT_SLOT));

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectBeltSlotPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    SelectBeltSlotPayload::uuid,
                    ByteBufCodecs.VAR_INT,
                    SelectBeltSlotPayload::slot,
                    SelectBeltSlotPayload::new);

    public static void handle(SelectBeltSlotPayload payload, ServerPlayer player) {
        if (player.isSpectator()) return;
        ToolbeltItem.applySelection(
                player, payload.uuid(), payload.slot(), Component.translatable(Const.LangKey.Item.INVENTORY_FULL));
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
