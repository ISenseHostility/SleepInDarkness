package tech.jarno.sleep_in_darkness.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.event.GameEvents;

@Mod(SleepInDarkness.MOD_ID)
public class NeoForgeSleepInDarkness {

    public NeoForgeSleepInDarkness(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);
        Balm.initializeMod(SleepInDarkness.MOD_ID, context, SleepInDarkness::initialize);

        NeoForge.EVENT_BUS.register(this);
    }

    // Runs after every other listener, so the light check only applies once vanilla and other mods have allowed the
    // attempt (a mod that allows naps by day clears vanilla's "not now" before this runs).
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onAttemptSleep(CanPlayerSleepEvent event) {
        // Never replace or clear a problem that vanilla or another mod has set.
        if (event.getProblem() != null) {
            return;
        }

        Player.BedSleepingProblem problem = GameEvents.onAttemptSleep(event.getEntity(), event.getPos());
        if (problem != null) {
            event.setProblem(problem);
        }
    }
}
