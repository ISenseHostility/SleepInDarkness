package tech.jarno.sleep_in_darkness.fabric.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ClientModInitializer;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.client.SleepInDarknessClient;

public class FabricSleepInDarknessClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(SleepInDarkness.MOD_ID, FabricLoadContext.INSTANCE, SleepInDarknessClient::initialize);
    }
}
