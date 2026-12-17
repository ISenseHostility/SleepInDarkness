package tech.jarno.sleep_in_darkness.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.client.SleepInDarknessClient;
import tech.jarno.sleep_in_darkness.event.GameEvents;

@Mod(SleepInDarkness.MOD_ID)
public class ForgeSleepInDarkness {

    public ForgeSleepInDarkness(FMLJavaModLoadingContext context) {
        final var loadContext = new ForgeLoadContext(context.getModBusGroup());
        Balm.initializeMod(SleepInDarkness.MOD_ID, loadContext, SleepInDarkness::initialize);
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(SleepInDarkness.MOD_ID, loadContext, SleepInDarknessClient::initialize);
        }

        // Runs after the other listeners, so a refusal from another mod takes precedence.
        PlayerSleepInBedEvent.BUS.addListener(Priority.LOWEST, this::onAttemptSleep);
    }

    private void onAttemptSleep(PlayerSleepInBedEvent event) {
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
