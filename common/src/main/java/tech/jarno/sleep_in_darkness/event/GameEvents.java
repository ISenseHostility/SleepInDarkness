package tech.jarno.sleep_in_darkness.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessAdvancements;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.light.LightCheck;

public class GameEvents {

    /**
     * Runs once vanilla and other mods have allowed a sleep attempt. By then vanilla has made the bed the player's
     * respawn point, so a bright bed still counts for that. The game shows the problem's message to the player.
     */
    public static Player.@Nullable BedSleepingProblem onAttemptSleep(Player player, BlockPos bedPos) {
        LightCheck.Result result = LightCheck.attempt(player, bedPos);
        if (!result.canSleep()) {
            return new Player.BedSleepingProblem(SleepInDarknessTexts.sleepProblem(result, SleepInDarkness.config()));
        }

        if (player instanceof ServerPlayer serverPlayer) {
            DaySleep.goToBed(serverPlayer, bedPos, serverPlayer.level().getDefaultClockTime());
        }
        return null;
    }

    public static void onPlayerTick(ServerPlayer player) {
        wakeInLight(player);
        long dayTime = player.level().getDefaultClockTime();
        // First, so that a day in bed is over at nightfall before the night's rest would start.
        DaySleep.tick(player, dayTime);
        SleepQuality.tick(player, dayTime);
    }

    /** With lightWakesYouUp on, wakes a sleeping player once block light brightens their bed past the limits. */
    private static void wakeInLight(ServerPlayer player) {
        if (!player.isSleeping()) {
            return;
        }
        SleepInDarknessConfig config = SleepInDarkness.config();
        if (!config.lightWakesYouUp) {
            return;
        }

        player.getSleepingPos().ifPresent(bedPos -> {
            LightCheck.Result result = LightCheck.checkAsleep(player, bedPos);
            if (!result.canSleep()) {
                player.stopSleepInBed(false, true);
                // After waking, which can put the number of sleeping players on the same spot of the screen.
                player.sendOverlayMessage(SleepInDarknessTexts.wokenUp(result, config));
                SleepInDarknessAdvancements.RUDE_AWAKENING.awardTo(player);
            }
        });
    }
}
