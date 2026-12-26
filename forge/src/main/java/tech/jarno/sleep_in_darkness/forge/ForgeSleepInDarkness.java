package tech.jarno.sleep_in_darkness.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.event.level.SleepFinishedTimeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.client.SleepInDarknessClient;
import tech.jarno.sleep_in_darkness.event.DaySleep;

/** The Forge entrypoint. The light check itself hooks into sleeping through the PlayerMixin. */
@Mod(SleepInDarkness.MOD_ID)
public class ForgeSleepInDarkness {

    public ForgeSleepInDarkness(FMLJavaModLoadingContext context) {
        final var loadContext = new ForgeLoadContext(context.getModBusGroup());
        Balm.initializeMod(SleepInDarkness.MOD_ID, loadContext, SleepInDarkness::initialize);
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(SleepInDarkness.MOD_ID, loadContext, SleepInDarknessClient::initialize);
        }

        SleepingTimeCheckEvent.BUS.addListener(ForgeSleepInDarkness::onSleepingTimeCheck);
        SleepFinishedTimeEvent.BUS.addListener(ForgeSleepInDarkness::onSleepFinished);
    }

    /** Lets players go to bed by day, and stay there. */
    private static void onSleepingTimeCheck(SleepingTimeCheckEvent event) {
        // Leave it alone if another mod has decided.
        if (event.getResult() == Result.DEFAULT
                && event.getSleepingLocation().filter(bedPos -> DaySleep.allows(event.getEntity(), bedPos)).isPresent()) {
            event.setResult(Result.ALLOW);
        }
    }

    /** Skips to nightfall instead of the morning when players sleep by day. */
    private static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel level && DaySleep.skipsTheDay(level)) {
            level.dimensionType().defaultClock().ifPresent(clock ->
                    event.setTimeAddition(level.getServer().clockManager().getTimeMarker(clock, ClockTimeMarkers.NIGHT)));
        }
    }
}
