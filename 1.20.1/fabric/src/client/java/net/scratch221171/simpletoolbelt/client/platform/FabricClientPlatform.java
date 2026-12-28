package net.scratch221171.simpletoolbelt.client.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.scratch221171.simpletoolbelt.client.mixin.MultiPlayerGameModeInvoker;
import net.scratch221171.simpletoolbelt.common.network.STPayload;
import net.scratch221171.simpletoolbelt.network.FabricNetwork;

public final class FabricClientPlatform implements STClientPlatform {
    @Override
    public void sendToServer(STPayload payload) {
        // Forgeと違い、このmodのないサーバーにも接続できる
        ResourceLocation channel = FabricNetwork.channelOf(payload.getClass());
        if (ClientPlayNetworking.canSend(channel)) ClientPlayNetworking.send(channel, FabricNetwork.encode(payload));
    }

    @Override
    public void sendSelectedHotbarSlotToServer() {
        if (Minecraft.getInstance().gameMode instanceof MultiPlayerGameModeInvoker gameMode) {
            gameMode.simpletoolbelt$ensureHasSentCarriedItem();
        }
    }

    @Override
    public KeyMapping createInGameKeyMapping(String name, InputConstants.Type type, int keyCode, String category) {
        return new KeyMapping(name, type, keyCode, category);
    }

    @Override
    public boolean isActiveInGame(KeyMapping mapping) {
        return true;
    }
}
