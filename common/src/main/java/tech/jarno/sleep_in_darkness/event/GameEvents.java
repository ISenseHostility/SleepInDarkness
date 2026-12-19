package tech.jarno.sleep_in_darkness.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.light.LightCheck;

public class GameEvents {

    public static Player.BedSleepingProblem onAttemptSleep(Player player, BlockPos bedPos) {
        LightCheck.Result result = LightCheck.check(player, bedPos);
        if (result.canSleep()) {
            return null;
        }

        // The problems in this version carry no message of their own, so show it here.
        player.displayClientMessage(SleepInDarknessTexts.sleepProblem(result.verdict()), true);
        return Player.BedSleepingProblem.NOT_POSSIBLE_HERE;
    }
}
