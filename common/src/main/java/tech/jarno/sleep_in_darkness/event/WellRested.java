package tech.jarno.sleep_in_darkness.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;
import tech.jarno.sleep_in_darkness.light.LightCheck;

import java.util.Map;
import java.util.WeakHashMap;

/** With wellRested on, gives players who slept through the night in complete darkness Regeneration in the morning. */
public final class WellRested {

    /** How long the Regeneration lasts, in ticks. */
    public static final int DURATION = 30 * 20;

    private static final int DAY_LENGTH = 24000;

    /** The time of day when it gets too light to sleep and the game wakes everyone who's still in bed. */
    private static final int DAWN = 23460;

    /**
     * A player's night in bed.
     *
     * @param dawns how many dawns the world had seen when they fell asleep
     * @param dark  whether their bed has been completely dark since
     */
    private record Night(long dawns, boolean dark) {
    }

    private static final Map<ServerPlayer, Night> NIGHTS = new WeakHashMap<>();

    /**
     * Follows a player through the night. The night is over once dawn has passed, whether the game skipped to it or the
     * player lay in bed until then, so getting up in the middle of the night doesn't count.
     *
     * @param dayTime the time of the player's level in ticks, which counts on from day to day
     */
    public static void tick(ServerPlayer player, long dayTime) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        if (!config.wellRested) {
            NIGHTS.remove(player);
            return;
        }

        long dawns = Math.floorDiv(dayTime - DAWN, DAY_LENGTH);
        Night night = NIGHTS.get(player);
        if (player.isSleeping()) {
            boolean dark = player.getSleepingPos()
                    .filter(bedPos -> LightCheck.isCompletelyDark(player.level(), bedPos, config))
                    .isPresent();
            NIGHTS.put(player, night == null ? new Night(dawns, dark) : new Night(night.dawns(), night.dark() && dark));
        } else if (night != null) {
            NIGHTS.remove(player);
            if (night.dark() && dawns > night.dawns()) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, DURATION));
            }
        }
    }

    private WellRested() {
    }
}
