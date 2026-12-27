package net.scratch221171.simpletoolbelt.common.network;

import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.registry.STEnchantments;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

// C2S
public record ToggleAutoSwitchPayload() implements STPayload {
    public ToggleAutoSwitchPayload(FriendlyByteBuf buffer) {
        this();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {}

    public static void handle(ToggleAutoSwitchPayload payload, ServerPlayer player) {
        STUtils.findAnyBeltWithCondition(
                        player,
                        stack -> EnchantmentHelper.getItemEnchantmentLevel(STEnchantments.HANDY.get(), stack) > 0)
                .ifPresent(stack -> {
                    boolean enabled = !STPlatform.INSTANCE.isAutoSwitchEnabled(player);
                    STPlatform.INSTANCE.setAutoSwitchEnabled(player, enabled);
                    player.displayClientMessage(
                            Component.translatable(
                                    Const.LangKey.Item.TOGGLE_AUTO_SWITCH,
                                    enabled
                                            ? Component.literal("ON").withStyle(ChatFormatting.GREEN)
                                            : Component.literal("OFF").withStyle(ChatFormatting.RED)),
                            true);
                });
    }
}
