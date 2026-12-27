package net.scratch221171.simpletoolbelt.client.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.scratch221171.simpletoolbelt.common.network.STPayload;
import net.scratch221171.simpletoolbelt.mixin.MultiPlayerGameModeInvoker;
import net.scratch221171.simpletoolbelt.network.ForgeNetwork;

public final class ForgeClientPlatform implements STClientPlatform {
    @Override
    public void sendToServer(STPayload payload) {
        ForgeNetwork.CHANNEL.sendToServer(payload);
    }

    @Override
    public void sendSelectedHotbarSlotToServer() {
        if (Minecraft.getInstance().gameMode instanceof MultiPlayerGameModeInvoker gameMode) {
            gameMode.simpletoolbelt$ensureHasSentCarriedItem();
        }
    }

    @Override
    public KeyMapping createInGameKeyMapping(String name, InputConstants.Type type, int keyCode, String category) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, type, keyCode, category);
    }

    @Override
    public boolean isActiveInGame(KeyMapping mapping) {
        return mapping.getKeyConflictContext().conflicts(KeyConflictContext.IN_GAME);
    }
}
