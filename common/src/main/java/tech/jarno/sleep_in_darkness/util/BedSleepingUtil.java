package tech.jarno.sleep_in_darkness.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;

public class BedSleepingUtil {

  public static boolean canSleepInBed(Player player, BlockPos bedPos) {
    Level level = player.level();
    // Beds in this tag, like the hammocks from Comforts and Sleep Tight, are made for napping by day, so the light rule
    // doesn't apply to them.
    if (level.getBlockState(bedPos).is(SleepInDarkness.IGNORES_LIGHT)) {
      return true;
    }

    SleepInDarknessConfig config = SleepInDarkness.config();
    // The brighter of block light and sky light, with the sky dimmed for the time of day and the weather.
    int lightLevel = level.getMaxLocalRawBrightness(bedPos);
    int blockLightLevel = level.getBrightness(LightLayer.BLOCK, bedPos);
    int skyLightLevel = Math.max(0, level.getBrightness(LightLayer.SKY, bedPos) - level.getSkyDarken());

    return lightLevel <= limit(config.maxLightLevel)
        && blockLightLevel <= limit(config.maxBlockLightLevel)
        && skyLightLevel <= limit(config.maxSkyLightLevel);
  }

  /** Light levels run from 0 to 15, so a configured limit outside that range is treated as the nearest end. */
  private static int limit(int configuredLimit) {
    return Math.max(0, Math.min(15, configuredLimit));
  }
}
