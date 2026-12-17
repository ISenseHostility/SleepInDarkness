package tech.jarno.sleep_in_darkness.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.forge.client.ForgeSleepInDarknessClient;
import tech.jarno.sleep_in_darkness.event.GameEvents;

@Mod(SleepInDarkness.MOD_ID)
public class ForgeSleepInDarkness {

    public ForgeSleepInDarkness() {
        // Early Forge 47 builds don't pass the loading context to the mod constructor, so it is fetched here instead.
        final var loadContext = new ForgeLoadContext(FMLJavaModLoadingContext.get().getModEventBus());
        Balm.initialize(SleepInDarkness.MOD_ID, loadContext, SleepInDarkness::initialize);

        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initialize(SleepInDarkness.MOD_ID, loadContext, ForgeSleepInDarknessClient::initialize);
        }

        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onAttemptSleep(PlayerSleepInBedEvent event) {
        // Never replace or clear a problem that another mod has set.
        if (event.getResultStatus() != null) {
            return;
        }

        Player.BedSleepingProblem problem = GameEvents.onAttemptSleep(event.getEntity(), event.getPos());
        if (problem != null) {
            event.setResult(problem);
        }
    }

}
