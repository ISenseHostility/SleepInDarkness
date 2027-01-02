package tech.jarno.sleep_in_darkness.event;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessAdvancements;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.light.LightCheck;
import tech.jarno.sleep_in_darkness.light.LightSource;

import java.util.List;

public class GameEvents {

    private static final ResourceLocation UNDER_THE_STARS = SleepInDarkness.id("under_the_stars");
    private static final int NEW_MOON = 4;

    /** How many lights sparkle at once at most. A lake of lava next to a bed has a lot more. */
    private static final int MAX_SPARKLES = 16;

    /**
     * Runs once vanilla and other mods have allowed a sleep attempt. By then vanilla has made the bed the player's
     * respawn point, so a bright bed still counts for that.
     */
    public static Player.BedSleepingProblem onAttemptSleep(Player player, BlockPos bedPos) {
        LightCheck.Result result = LightCheck.attempt(player, bedPos);
        if (!result.canSleep()) {
            SleepInDarknessConfig config = SleepInDarkness.config();
            Component message = blameLight(player, bedPos, result, SleepInDarknessTexts.sleepProblem(result, config));
            // The problems in this version carry no message of their own, so show it here.
            player.displayClientMessage(message, true);
            return Player.BedSleepingProblem.NOT_POSSIBLE_HERE;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            DaySleep.goToBed(serverPlayer, bedPos, serverPlayer.level().getDayTime());
        }
        return null;
    }

    public static void onPlayerTick(ServerPlayer player) {
        if (player.isSleeping()) {
            sleepUnderTheStars(player);
        }
        wakeInLight(player);
        long dayTime = player.level().getDayTime();
        // First, so that a day in bed is over at nightfall before the night's rest would start.
        DaySleep.tick(player, dayTime);
        SleepQuality.tick(player, dayTime);
    }

    /**
     * Grants Under the Stars to a player who sleeps under the open sky at a new moon. In this version, advancements have
     * no condition for the open sky.
     */
    private static void sleepUnderTheStars(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Advancement advancement = level.getServer().getAdvancements().getAdvancement(UNDER_THE_STARS);
        if (advancement != null && level.isNight() && level.getMoonPhase() == NEW_MOON && level.canSeeSky(player.blockPosition())) {
            player.getAdvancements().award(advancement, "slept_under_a_new_moon");
        }
    }

    /** With lightWakesYouUp on, wakes a sleeping player once block light brightens their bed past the limits. */
    private static void wakeInLight(ServerPlayer player) {
        if (!player.isSleeping()) {
            return;
        }
        SleepInDarknessConfig config = SleepInDarkness.config();
        if (!config.lightWakesYouUp) {
            return;
        }

        player.getSleepingPos().ifPresent(bedPos -> {
            LightCheck.Result result = LightCheck.checkAsleep(player, bedPos);
            if (!result.canSleep()) {
                player.stopSleepInBed(false, true);
                // After waking, which can put the number of sleeping players on the same spot of the screen.
                player.displayClientMessage(blameLight(player, bedPos, result, SleepInDarknessTexts.wokenUp(result, config)), true);
                SleepInDarknessAdvancements.RUDE_AWAKENING.awardTo(player);
            }
        });
    }

    /**
     * Adds the name of the block that lights up the bed to the message, if there is one, and how many others are too bright
     * as well. It also shows the player where they all are. If it's the sky that's too bright, it names that instead.
     */
    private static Component blameLight(Player player, BlockPos bedPos, LightCheck.Result result, Component message) {
        List<BlockPos> sources = LightSource.findAll(player.level(), bedPos, SleepInDarkness.config());
        if (sources.isEmpty()) {
            return LightCheck.brightSky(player.level(), bedPos, result, SleepInDarkness.config())
                    .map(sky -> SleepInDarknessTexts.withLightSource(message, SleepInDarknessTexts.sky(sky), 0))
                    .orElse(message);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            sources.stream().limit(MAX_SPARKLES).forEach(pos -> LightSource.sparkle(serverPlayer, pos));
        }
        return SleepInDarknessTexts.withLightSource(message, LightSource.nameAt(player.level(), sources.get(0)), sources.size() - 1);
    }
}
