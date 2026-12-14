package tech.jarno.sleep_in_darkness.event;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import tech.jarno.sleep_in_darkness.util.BedSleepingUtil;

public class GameEvents {
    // The game shows the problem's message to the player when the sleep attempt fails.
    private static final Player.BedSleepingProblem TOO_BRIGHT = new Player.BedSleepingProblem(
            Component.translatable("notification.sleep_in_darkness.too_bright").withStyle(ChatFormatting.RED));

    public static Player.@Nullable BedSleepingProblem onAttemptSleep(Player player, BlockPos bedPos) {
        return BedSleepingUtil.canSleepInBed(player, bedPos) ? null : TOO_BRIGHT;
    }
}
