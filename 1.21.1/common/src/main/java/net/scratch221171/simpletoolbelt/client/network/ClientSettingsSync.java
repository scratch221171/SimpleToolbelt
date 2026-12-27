package net.scratch221171.simpletoolbelt.client.network;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.network.AlreadyTakenOutSettingsPayload;
import net.scratch221171.simpletoolbelt.common.network.AutoSwitchSettingsPayload;
import net.scratch221171.simpletoolbelt.common.network.ForcedHotbarSlotSettingsPayload;
import net.scratch221171.simpletoolbelt.config.ClientConfig;
import net.scratch221171.simpletoolbelt.config.VersionedClientConfig;

public final class ClientSettingsSync {
    private ClientSettingsSync() {}

    public static void sendToServer() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.getConnection() == null) return;
            STClientPlatform.INSTANCE.sendToServer(new AutoSwitchSettingsPayload(
                    List.copyOf(VersionedClientConfig.Behaviour.AutoSwitchCondition.HELD_ITEM_WHITELIST.get()),
                    ClientConfig.Behaviour.AutoSwitchCondition.ALLOW_EMPTY_HAND.get()));
            STClientPlatform.INSTANCE.sendToServer(new ForcedHotbarSlotSettingsPayload(
                    ClientConfig.Behaviour.RadialMenu.FORCED_HOTBAR_SLOT.getAsInt()));
            STClientPlatform.INSTANCE.sendToServer(
                    new AlreadyTakenOutSettingsPayload(ClientConfig.Behaviour.RadialMenu.ALREADY_TAKEN_OUT.get()));
        });
    }
}
