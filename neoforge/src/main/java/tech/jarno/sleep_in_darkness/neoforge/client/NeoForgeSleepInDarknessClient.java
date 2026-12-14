package tech.jarno.sleep_in_darkness.neoforge.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.client.SleepInDarknessClient;

@Mod(value = SleepInDarkness.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeSleepInDarknessClient {

    public NeoForgeSleepInDarknessClient(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);
        BalmClient.initializeMod(SleepInDarkness.MOD_ID, context, SleepInDarknessClient::initialize);
    }
}
