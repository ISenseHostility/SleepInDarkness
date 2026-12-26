package tech.jarno.sleep_in_darkness.event;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessAdvancements;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.light.LightCheck;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Sleeping by day. The game only lets players sleep under a dark sky. With sleepThroughTheDay on, daylight alone doesn't
 * keep them out of bed: like at night, it only has to be dark enough at the bed. Then they sleep until nightfall instead
 * of until the morning. Each loader has its own way to change the game's mind about daylight, and asks this class.
 */
public final class DaySleep {

    /** The time of day when the night starts, and the game wakes those who slept through the day. */
    public static final int NIGHTFALL = 13000;

    /** How long before nightfall the sun sets. Whoever goes to bed from then on does so for the night. */
    private static final int SUNSET = 1000;

    /** Who went to bed by day, and when, in ticks. They stay in here until they get up or the night starts. */
    private static final Map<ServerPlayer, Long> BEDTIMES = new WeakHashMap<>();

    /**
     * Whether a player may sleep even though the sun is up. This is only about the daylight outside: whether it's dark
     * enough at the bed is up to the light check, which comes later when someone goes to bed. For a player who's asleep
     * already, it's whether they may stay in bed. Those who went to bed at night still get up at dawn.
     */
    public static boolean allows(Player player, BlockPos bedPos) {
        if (player.isSleeping()) {
            return player instanceof ServerPlayer && BEDTIMES.containsKey(player) && isBedForTheNight(player.level(), bedPos);
        }
        return isPossible(player.level(), bedPos);
    }

    private static boolean isPossible(Level level, BlockPos bedPos) {
        // Where the light doesn't matter there's no telling whether it's dark enough, so those beds keep their own times.
        return SleepInDarkness.config().sleepThroughTheDay && level.isBrightOutside() && LightCheck.appliesTo(level, bedPos)
                && isBedForTheNight(level, bedPos);
    }

    /** Whether there's a bed for which only the daylight can be the problem, and not the dimension it's in. */
    private static boolean isBedForTheNight(Level level, BlockPos bedPos) {
        return level.getBlockState(bedPos).getBlock() instanceof BedBlock
                && level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, bedPos).canSleep() == BedRule.Rule.WHEN_DARK;
    }

    /** Remembers a player who's about to fall asleep, if they do so by day. */
    static void goToBed(ServerPlayer player, BlockPos bedPos, long dayTime) {
        if (isPossible(player.level(), bedPos)) {
            BEDTIMES.put(player, dayTime);
        }
    }

    /** Whether this player is asleep while the sun is up. */
    static boolean isAsleepByDay(ServerPlayer player) {
        return player.isSleeping() && BEDTIMES.containsKey(player) && player.level().isBrightOutside();
    }

    /** Whether the game should skip to nightfall instead of the morning once enough players are asleep. */
    public static boolean skipsTheDay(ServerLevel level) {
        return level.players().stream().anyMatch(player -> isAsleepByDay(player) && !isForTheNight(BEDTIMES.get(player)));
    }

    /** The message about how many players are asleep, which only knows the night. */
    public static Component sleepStatus(ServerLevel level, Component message) {
        return message.getContents() instanceof TranslatableContents contents
                && contents.getKey().equals("sleep.skipping_night") && skipsTheDay(level)
                ? SleepInDarknessTexts.skippingDay()
                : message;
    }

    /**
     * Follows a player who went to bed by day until nightfall. If the game skipped to it, they're awake already. If they
     * lay in bed until then, because others on the server were awake or a mod speeds up time instead, this wakes them.
     */
    static void tick(ServerPlayer player, long dayTime) {
        Long bedtime = BEDTIMES.get(player);
        if (bedtime == null) {
            return;
        }
        if (nightfalls(dayTime) > nightfalls(bedtime)) {
            BEDTIMES.remove(player);
            if (player.isAlive() && !isForTheNight(bedtime)) {
                SleepInDarknessAdvancements.NIGHT_SHIFT.awardTo(player);
                if (player.isSleeping()) {
                    player.stopSleepInBed(false, true);
                }
            }
        } else if (!player.isSleeping()) {
            BEDTIMES.remove(player);
        }
    }

    private static boolean isForTheNight(long bedtime) {
        return nightfalls(bedtime + SUNSET) > nightfalls(bedtime);
    }

    /** How many nights the world had seen the start of by this time. */
    private static long nightfalls(long dayTime) {
        return Math.floorDiv(dayTime - NIGHTFALL, SleepQuality.DAY_LENGTH);
    }

    private DaySleep() {
    }
}
