package tech.jarno.sleep_in_darkness.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;
import tech.jarno.sleep_in_darkness.light.LightCheck;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * What a night's sleep does to players in the morning. With wellRested on, a night in complete darkness gives them
 * Regeneration. With restlessNights on, a night in a bed that's only just dark enough gives them Slowness.
 */
public final class SleepQuality {

    /** How long the effects last, in ticks. */
    public static final int DURATION = 30 * 20;

    /** The light level that makes a night restless: as bright as under the open sky on a usual night. */
    public static final int RESTLESS_LIGHT = 4;

    private static final int DAY_LENGTH = 24000;

    /** The time of day when it gets too light to sleep and the game wakes everyone who's still in bed. */
    private static final int DAWN = 23460;

    /**
     * A player's night in bed.
     *
     * @param dawns how many dawns the world had seen when they fell asleep
     * @param light the brightest light level at their bed since, or 0 if it can't disturb them
     * @param dark  whether their bed has been completely dark since
     */
    private record Night(long dawns, int light, boolean dark) {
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
        if (!config.wellRested && !config.restlessNights) {
            NIGHTS.remove(player);
            return;
        }

        long dawns = Math.floorDiv(dayTime - DAWN, DAY_LENGTH);
        Night night = NIGHTS.get(player);
        if (player.isSleeping()) {
            player.getSleepingPos().ifPresent(bedPos -> {
                int light = LightCheck.nightLight(player.level(), bedPos, config);
                int disturbing = LightCheck.lightMatters(player, bedPos) ? light : 0;
                NIGHTS.put(player, night == null
                        ? new Night(dawns, disturbing, light == 0)
                        : new Night(night.dawns(), Math.max(night.light(), disturbing), night.dark() && light == 0));
            });
        } else if (night != null) {
            NIGHTS.remove(player);
            if (dawns <= night.dawns()) {
                return;
            }
            if (config.wellRested && night.dark()) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, DURATION));
            }
            if (config.restlessNights && night.light() >= RESTLESS_LIGHT) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DURATION));
            }
        }
    }

    private SleepQuality() {
    }
}
