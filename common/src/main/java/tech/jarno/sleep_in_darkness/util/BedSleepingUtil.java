package tech.jarno.sleep_in_darkness.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import tech.jarno.sleep_in_darkness.SleepInDarkness;

public class BedSleepingUtil {

  public static boolean canSleepInBed(Player player, BlockPos bedPos) {
    Level level = player.level();
    // Beds in this tag, like the hammocks from Comforts and Sleep Tight, are made for napping by day, so the light rule
    // doesn't apply to them.
    if (level.getBlockState(bedPos).is(SleepInDarkness.IGNORES_LIGHT)) {
      return true;
    }

    int lightLevel = level.getMaxLocalRawBrightness(bedPos);
    int allowedLightLevel = SleepInDarkness.config().maxLightLevel;

    return lightLevel <= allowedLightLevel;
  }
}
