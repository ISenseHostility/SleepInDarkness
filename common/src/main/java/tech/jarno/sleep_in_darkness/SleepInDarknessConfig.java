package tech.jarno.sleep_in_darkness;

import net.blay09.mods.balm.api.config.BalmConfigData;
import net.blay09.mods.balm.api.config.Comment;
import net.blay09.mods.balm.api.config.Config;

@Config(SleepInDarkness.MOD_ID)
public class SleepInDarknessConfig implements BalmConfigData {
    @Comment("The brightest light level a bed may be in for you to fall asleep, from 0 to 15. This counts block light and sky light, whichever is brighter. 0 needs complete darkness and 15 turns this limit off.")
    public int maxLightLevel = 7;

    @Comment("The brightest block light (torches, lanterns, lava...) a bed may be in, from 0 to 15. It applies on top of maxLightLevel. 15 turns this limit off.")
    public int maxBlockLightLevel = 15;

    @Comment("The brightest sky light (sunlight and moonlight) a bed may be in, from 0 to 15. It applies on top of maxLightLevel. 15 turns this limit off.")
    public int maxSkyLightLevel = 15;
}
