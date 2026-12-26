package tech.jarno.sleep_in_darkness;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** The advancements the mod grants itself, for things the game has no trigger for. The others are up to the game. */
public enum SleepInDarknessAdvancements {
    /** For sleeping through the day until nightfall. */
    NIGHT_SHIFT("night_shift", "slept_through_the_day"),
    /** For being woken up by a light, with lightWakesYouUp on. */
    RUDE_AWAKENING("rude_awakening", "woken_up_by_light");

    private final ResourceLocation id;
    private final String criterion;

    SleepInDarknessAdvancements(String name, String criterion) {
        this.id = SleepInDarkness.id(name);
        this.criterion = criterion;
    }

    public void awardTo(ServerPlayer player) {
        // Data packs can take advancements out.
        Advancement advancement = player.level().getServer().getAdvancements().getAdvancement(id);
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }
}
