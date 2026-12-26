package tech.jarno.sleep_in_darkness.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.ClockAdjustment;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.event.DaySleep;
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
        if (isKeptAwakeByDaylight(event) && DaySleep.allows(event.getEntity(), event.getPos())) {
            event.setProblem(hasMonstersNearby(event.getEntity(), event.getPos()) ? Player.BedSleepingProblem.NOT_SAFE : null);
        }
        // Never replace or clear a problem that vanilla or another mod has set.
        if (event.getProblem() != null) {
            return;
        }

        Player.BedSleepingProblem problem = GameEvents.onAttemptSleep(event.getEntity(), event.getPos());
        if (problem != null) {
            event.setProblem(problem);
        }
    }

    /** Whether the daylight is the only thing the game has against this attempt, and no other mod has changed that. */
    private static boolean isKeptAwakeByDaylight(CanPlayerSleepEvent event) {
        ServerPlayer player = event.getEntity();
        Player.BedSleepingProblem problem = event.getProblem();
        return problem != null && problem == event.getVanillaProblem() && !player.isSleeping() && player.isAlive()
                && event.getState().getBlock() instanceof BedBlock
                && problem.equals(event.getLevel().environmentAttributes()
                        .getValue(EnvironmentAttributes.BED_RULE, event.getPos()).asProblem());
    }

    /** The game doesn't look for monsters once the daylight is a problem, so this does, in the same way. */
    private static boolean hasMonstersNearby(ServerPlayer player, BlockPos bedPos) {
        AABB surroundings = AABB.ofSize(Vec3.atBottomCenterOf(bedPos), 16, 10, 16);
        return !player.isCreative() && !player.level().getEntitiesOfClass(Monster.class, surroundings,
                monster -> monster.isPreventingPlayerRest(player.level(), player)).isEmpty();
    }

    /** Lets players who went to bed by day stay there, where the game would wake them on the next tick. */
    @SubscribeEvent
    public void onContinueSleeping(CanContinueSleepingEvent event) {
        if (!event.mayContinueSleeping() && event.getEntity() instanceof ServerPlayer player
                && player.getSleepingPos().filter(bedPos -> DaySleep.allows(player, bedPos)).isPresent()) {
            event.setContinueSleeping(true);
        }
    }

    /** Skips to nightfall instead of the morning when players sleep by day. */
    @SubscribeEvent
    public void onSleepFinished(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel level && DaySleep.skipsTheDay(level)) {
            event.setAdjustment(new ClockAdjustment.Marker(ClockTimeMarkers.NIGHT));
        }
    }
}
