package tech.jarno.sleep_in_darkness;

import net.blay09.mods.balm.api.config.BalmConfigData;
import net.blay09.mods.balm.api.config.Comment;
import net.blay09.mods.balm.api.config.Config;

@Config(SleepInDarkness.MOD_ID)
public class SleepInDarknessConfig implements BalmConfigData {
    @Comment("Determines the maximum allowed light level the bed must be in (inclusive).")
    public int maxLightLevel = 7;
}
