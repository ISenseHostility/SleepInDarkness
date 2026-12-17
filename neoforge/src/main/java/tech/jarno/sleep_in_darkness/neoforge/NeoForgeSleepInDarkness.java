package tech.jarno.sleep_in_darkness.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.event.GameEvents;

@Mod(SleepInDarkness.MOD_ID)
public class NeoForgeSleepInDarkness {

    public NeoForgeSleepInDarkness(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        Balm.initialize(SleepInDarkness.MOD_ID, context, SleepInDarkness::initialize);

        NeoForge.EVENT_BUS.register(this);
    }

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
