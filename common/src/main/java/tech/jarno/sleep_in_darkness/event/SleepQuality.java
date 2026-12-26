package tech.jarno.sleep_in_darkness.event;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;
import tech.jarno.sleep_in_darkness.light.LightCheck;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * What a night's sleep does to players. With wellRested on, a night in complete darkness gives them Regeneration in the
 * morning. In a bed that's only just dark enough the night is restless: with restlessNights on it gives them Slowness,
 * and with phantomsAfterRestlessNights on it doesn't count as rest, so phantoms come for them in the end. The same goes
 * for the rest they get by day, but the effects are only for a whole night.
 */
public final class SleepQuality {

    static final int DAY_LENGTH = 24000;

    /** The time of day when it gets too light to sleep and the game wakes everyone who's still in bed. */
    private static final int DAWN = 23460;

    /** The light level at a bed where the light can't disturb the sleeper: less than any light level. */
    private static final int UNDISTURBED = -1;

    /**
     * A player's night in bed.
     *
     * @param start         the time in ticks when they fell asleep
     * @param timeSinceRest how long they had gone without rest by then, in ticks
     * @param light         the brightest light level at their bed since
     * @param disturbance   the same, but only for as long as the light could disturb them
     * @param byDay         whether this is still the day before, for someone who went to bed by day
     */
    private record Night(long start, int timeSinceRest, int light, int disturbance, boolean byDay) {
        boolean isRestless(SleepInDarknessConfig config) {
            return disturbance >= LightCheck.limit(config.restlessNightsLightLevel);
        }
    }

    private static final Map<ServerPlayer, Night> NIGHTS = new WeakHashMap<>();

    /** How long each player had gone without rest when they were last awake. The game resets its count in bed. */
    private static final Map<ServerPlayer, Integer> TIME_SINCE_REST = new WeakHashMap<>();

    /**
     * Follows a player through the night. The effects wait for the morning: the night is over once dawn has passed,
     * whether the game skipped to it or the player lay in bed until then, so getting up in the middle of the night
     * doesn't give any.
     *
     * @param dayTime the time of the player's level in ticks, which counts on from day to day
     */
    public static void tick(ServerPlayer player, long dayTime) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        if (!config.wellRested && !config.restlessNights && !config.phantomsAfterRestlessNights) {
            NIGHTS.remove(player);
            TIME_SINCE_REST.remove(player);
            return;
        }

        if (player.isSleeping()) {
            sleep(player, dayTime, config);
            return;
        }
        Night night = NIGHTS.remove(player);
        // Someone who died in bed starts over, the way the game does it.
        if (night != null && player.isAlive()) {
            wakeUp(player, night, dayTime, config);
        }
        TIME_SINCE_REST.put(player, player.getStats().getValue(timeSinceRest()));
    }

    private static void sleep(ServerPlayer player, long dayTime, SleepInDarknessConfig config) {
        player.getSleepingPos().ifPresent(bedPos -> {
            boolean byDay = DaySleep.isAsleepByDay(player);
            int light = byDay
                    ? LightCheck.currentLight(player.level(), bedPos, config)
                    : LightCheck.nightLight(player.level(), bedPos, config);
            int disturbance = LightCheck.lightMatters(player, bedPos) ? light : UNDISTURBED;
            Night before = NIGHTS.get(player);
            if (before != null && before.byDay() && !byDay) {
                // Still in bed when it gets dark: from here on it's a night's sleep, as if they went to bed just now.
                keepFromResting(player, before, dayTime, config);
                TIME_SINCE_REST.put(player, player.getStats().getValue(timeSinceRest()));
                player.resetStat(timeSinceRest());
                before = null;
            }
            Night night = before == null
                    ? new Night(dayTime, TIME_SINCE_REST.getOrDefault(player, 0), light, disturbance, byDay)
                    : new Night(before.start(), before.timeSinceRest(), Math.max(before.light(), light),
                            Math.max(before.disturbance(), disturbance), byDay);
            NIGHTS.put(player, night);
            // Right away, and not only in the morning, so that leaving the game in bed doesn't count as rest either.
            keepFromResting(player, night, dayTime, config);
        });
    }

    private static void wakeUp(ServerPlayer player, Night night, long dayTime, SleepInDarknessConfig config) {
        keepFromResting(player, night, dayTime, config);
        if (dawns(dayTime) <= dawns(night.start())) {
            return;
        }

        boolean restless = night.isRestless(config);
        if (config.restlessNights && restless) {
            giveEffect(player, MobEffects.MOVEMENT_SLOWDOWN, config.restlessNightsSeconds);
        }
        // With wellRestedLightLevel raised a night could be both, and then the restless one counts.
        boolean disturbed = restless && (config.restlessNights || config.phantomsAfterRestlessNights);
        if (config.wellRested && !disturbed && night.light() <= LightCheck.limit(config.wellRestedLightLevel)) {
            giveEffect(player, MobEffects.REGENERATION, config.wellRestedSeconds);
        }
    }

    /**
     * With phantomsAfterRestlessNights on, undoes the rest a restless night gave a player. The game counts the time since
     * their last rest, and sends phantoms after three days without. Lying down resets that, so this sets it to what it
     * would be if they had stayed up.
     */
    private static void keepFromResting(ServerPlayer player, Night night, long dayTime, SleepInDarknessConfig config) {
        if (config.phantomsAfterRestlessNights && night.isRestless(config)) {
            // At most a day, in case someone changed the time by more.
            long timeInBed = Math.max(0, Math.min(DAY_LENGTH, dayTime - night.start()));
            int timeSinceRest = (int) Math.min(Integer.MAX_VALUE, night.timeSinceRest() + timeInBed);
            int missing = timeSinceRest - player.getStats().getValue(timeSinceRest());
            if (missing > 0) {
                // Unlike setting the statistic, this adds to scoreboards that follow it as well.
                player.awardStat(timeSinceRest(), missing);
            }
        }
    }

    private static Stat<?> timeSinceRest() {
        return Stats.CUSTOM.get(Stats.TIME_SINCE_REST);
    }

    /** How many dawns the world had seen by this time. */
    private static long dawns(long dayTime) {
        return Math.floorDiv(dayTime - DAWN, DAY_LENGTH);
    }

    private static void giveEffect(ServerPlayer player, Holder<MobEffect> effect, int seconds) {
        if (seconds > 0) {
            player.addEffect(new MobEffectInstance(effect, (int) Math.min(Integer.MAX_VALUE, seconds * 20L)));
        }
    }

    private SleepQuality() {
    }
}
