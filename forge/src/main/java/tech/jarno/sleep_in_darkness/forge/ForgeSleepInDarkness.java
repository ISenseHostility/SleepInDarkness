package tech.jarno.sleep_in_darkness.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.event.level.SleepFinishedTimeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.event.DaySleep;
import tech.jarno.sleep_in_darkness.forge.client.ForgeSleepInDarknessClient;

/** The Forge entrypoint. The light check itself hooks into sleeping through the PlayerMixin. */
@Mod(SleepInDarkness.MOD_ID)
public class ForgeSleepInDarkness {

    public ForgeSleepInDarkness() {
        // Early Forge 47 builds don't pass the loading context to the mod constructor, so it is fetched here instead.
        final var loadContext = new ForgeLoadContext(FMLJavaModLoadingContext.get().getModEventBus());
        Balm.initialize(SleepInDarkness.MOD_ID, loadContext, SleepInDarkness::initialize);

        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initialize(SleepInDarkness.MOD_ID, loadContext, ForgeSleepInDarknessClient::initialize);
        }

        MinecraftForge.EVENT_BUS.addListener(ForgeSleepInDarkness::onSleepingTimeCheck);
        MinecraftForge.EVENT_BUS.addListener(ForgeSleepInDarkness::onSleepFinished);
    }

    /** Lets players go to bed by day, and stay there. */
    private static void onSleepingTimeCheck(SleepingTimeCheckEvent event) {
        // Leave it alone if another mod has decided.
        if (event.getResult() == Event.Result.DEFAULT
                && event.getSleepingLocation().filter(bedPos -> DaySleep.allows(event.getEntity(), bedPos)).isPresent()) {
            event.setResult(Event.Result.ALLOW);
        }
    }

    /** Skips to nightfall instead of the morning when players sleep by day. */
    private static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel level && DaySleep.skipsTheDay(level)) {
            event.setTimeAddition(DaySleep.nextNightfall(level.getDayTime()));
        }
    }
}
