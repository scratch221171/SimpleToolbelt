package net.scratch221171.simpletoolbelt.client;

import net.minecraft.client.Minecraft;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.network.FinishMiningPayload;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

public final class MiningTracker {
    private static boolean mining;

    private MiningTracker() {}

    public static void onStartMining() {
        mining = true;
    }

    static void onClientTick() {
        // キーの変化ではなく状態を見る。1 tickに満たない短いクリックも、ここで終わったとわかる
        if (!mining || Minecraft.getInstance().options.keyAttack.isDown()) return;
        mining = false;
        if (Minecraft.getInstance().player == null
                || !ClientConfig.Behaviour.AutoSwitchCondition.RETURN_AFTER_AUTO_SWITCH.getAsBoolean()) return;

        STClientPlatform.INSTANCE.sendSelectedHotbarSlotToServer();
        STClientPlatform.INSTANCE.sendToServer(new FinishMiningPayload());
    }
}
