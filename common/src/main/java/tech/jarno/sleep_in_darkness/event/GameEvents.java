package tech.jarno.sleep_in_darkness.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.light.LightCheck;

public class GameEvents {
    // The game shows the problem's message to the player when the sleep attempt fails.
    private static final Player.BedSleepingProblem TOO_BRIGHT = new Player.BedSleepingProblem(
            SleepInDarknessTexts.sleepProblem(LightCheck.Verdict.TOO_BRIGHT));
    private static final Player.BedSleepingProblem HOLDING_LIGHT = new Player.BedSleepingProblem(
            SleepInDarknessTexts.sleepProblem(LightCheck.Verdict.HOLDING_LIGHT));

    public static Player.@Nullable BedSleepingProblem onAttemptSleep(Player player, BlockPos bedPos) {
        LightCheck.Result result = LightCheck.check(player, bedPos);
        if (result.canSleep()) {
            return null;
        }
        return result.verdict() == LightCheck.Verdict.HOLDING_LIGHT ? HOLDING_LIGHT : TOO_BRIGHT;
    }
}
