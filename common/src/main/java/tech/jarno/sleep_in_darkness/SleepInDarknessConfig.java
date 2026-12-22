package tech.jarno.sleep_in_darkness;

import net.blay09.mods.balm.api.config.BalmConfigData;
import net.blay09.mods.balm.api.config.Comment;
import net.blay09.mods.balm.api.config.Config;
import net.blay09.mods.balm.api.config.reflection.Synced;

// Every option is synced: the server sends its values to each player who joins, so the bed tooltip on the player's
// screen uses the server's limits.
@Config(SleepInDarkness.MOD_ID)
public class SleepInDarknessConfig implements BalmConfigData {
    @Synced
    @Comment("The brightest light level a bed may be in for you to fall asleep, from 0 to 15. This counts block light and sky light, whichever is brighter. 0 needs complete darkness and 15 turns this limit off.")
    public int maxLightLevel = 7;

    @Synced
    @Comment("The brightest block light (torches, lanterns, lava...) a bed may be in, from 0 to 15. It applies on top of maxLightLevel. 15 turns this limit off.")
    public int maxBlockLightLevel = 15;

    @Synced
    @Comment("The brightest sky light (sunlight and moonlight) a bed may be in, from 0 to 15. It applies on top of maxLightLevel. 15 turns this limit off.")
    public int maxSkyLightLevel = 15;

    @Synced
    @Comment("Whether a light you hold in either hand, like a torch or a lantern, counts toward the light level at your bed, the way a dynamic lights mod lights up your surroundings.")
    public boolean heldLightKeepsYouAwake = false;

    @Synced
    @Comment("Whether light wakes you up: if block light (torches, lanterns, lava...) brightens your bed past the limits while you sleep, you wake up. Sunlight and moonlight don't wake you.")
    public boolean lightWakesYouUp = false;

    @Synced
    @Comment("Whether the message that says it's too bright also shows the light level at your bed and the limit, like \"It's too bright to fall asleep here (11/7)\".")
    public boolean showLightLevelInMessage = false;
}
