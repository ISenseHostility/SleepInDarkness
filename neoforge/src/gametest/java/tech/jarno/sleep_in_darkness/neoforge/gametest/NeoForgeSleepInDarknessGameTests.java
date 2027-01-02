package tech.jarno.sleep_in_darkness.neoforge.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.gametest.SleepInDarknessGameTests;

/**
 * Registers the shared game tests on NeoForge. Only part of the gametest source set, so never shipped. The holder's
 * namespace and the unprefixed template name make the structure sleep_in_darkness:empty.
 */
@GameTestHolder(SleepInDarkness.MOD_ID)
@PrefixGameTestTemplate(false)
@EventBusSubscriber(modid = SleepInDarkness.MOD_ID)
public class NeoForgeSleepInDarknessGameTests {

    private static final String STRUCTURE = "empty";
    private static final int MAX_TICKS = SleepInDarknessGameTests.MAX_TICKS;
    private static final int MAX_TICKS_BY_DAY = SleepInDarknessGameTests.MAX_TICKS_BY_DAY;

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void sleepsInTheDark(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepsInTheDark(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void brightBedKeepsYouAwake(GameTestHelper helper) {
        SleepInDarknessGameTests.brightBedKeepsYouAwake(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void lightLimitIsInclusive(GameTestHelper helper) {
        SleepInDarknessGameTests.lightLimitIsInclusive(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void blockLightLimit(GameTestHelper helper) {
        SleepInDarknessGameTests.blockLightLimit(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void skyLightLimit(GameTestHelper helper) {
        SleepInDarknessGameTests.skyLightLimit(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void outOfRangeLimitsAreClamped(GameTestHelper helper) {
        SleepInDarknessGameTests.outOfRangeLimitsAreClamped(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void otherModsCanStillRefuse(GameTestHelper helper) {
        SleepInDarknessGameTests.otherModsCanStillRefuse(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void heldLightKeepsYouAwake(GameTestHelper helper) {
        SleepInDarknessGameTests.heldLightKeepsYouAwake(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void darkRoomLetsYouSleepByDay(GameTestHelper helper) {
        SleepInDarknessGameTests.darkRoomLetsYouSleepByDay(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void daylightKeepsYouAwake(GameTestHelper helper) {
        SleepInDarknessGameTests.daylightKeepsYouAwake(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void daylightTellsYouToWait(GameTestHelper helper) {
        SleepInDarknessGameTests.daylightTellsYouToWait(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void monstersKeepYouAwakeByDay(GameTestHelper helper) {
        SleepInDarknessGameTests.monstersKeepYouAwakeByDay(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void gettingUpOnTime(GameTestHelper helper) {
        SleepInDarknessGameTests.gettingUpOnTime(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void restlessDayBringsPhantoms(GameTestHelper helper) {
        SleepInDarknessGameTests.restlessDayBringsPhantoms(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS_BY_DAY, batch = "day")
    public static void sleepsThroughTheDay(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepsThroughTheDay(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void dimensionTagSkipsTheCheck(GameTestHelper helper) {
        SleepInDarknessGameTests.dimensionTagSkipsTheCheck(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void bedTooltipShowsTheLight(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipShowsTheLight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void bedTooltipNamesTheLightSource(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipNamesTheLightSource(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void messageNamesTheLightSource(GameTestHelper helper) {
        SleepInDarknessGameTests.messageNamesTheLightSource(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void lightBehindALampIsNotNamed(GameTestHelper helper) {
        SleepInDarknessGameTests.lightBehindALampIsNotNamed(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void textsMatchTheTranslations(GameTestHelper helper) {
        SleepInDarknessGameTests.textsMatchTheTranslations(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void configIsSyncedToPlayers(GameTestHelper helper) {
        SleepInDarknessGameTests.configIsSyncedToPlayers(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, batch = SleepInDarknessGameTests.SKY_DARKEN_BATCH)
    public static void skyDarkenMatchesTheServer(GameTestHelper helper) {
        SleepInDarknessGameTests.skyDarkenMatchesTheServer(helper);
    }

    /** Stands in for another mod that refuses sleep, for the other_mods_can_still_refuse test. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void refuseLikeAnotherMod(CanPlayerSleepEvent event) {
        if (SleepInDarknessGameTests.otherModRefuses) {
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        }
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void brightBedSetsYourSpawn(GameTestHelper helper) {
        SleepInDarknessGameTests.brightBedSetsYourSpawn(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void sleepMaskLetsYouSleep(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepMaskLetsYouSleep(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void lightWakesYouUp(GameTestHelper helper) {
        SleepInDarknessGameTests.lightWakesYouUp(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void moonlightDoesNotWakeYou(GameTestHelper helper) {
        SleepInDarknessGameTests.moonlightDoesNotWakeYou(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void bedTooltipByDayShowsTheNight(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipByDayShowsTheNight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void messageShowsTheLightIfAsked(GameTestHelper helper) {
        SleepInDarknessGameTests.messageShowsTheLightIfAsked(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void moonPhasesChangeTheNight(GameTestHelper helper) {
        SleepInDarknessGameTests.moonPhasesChangeTheNight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void darkNightLeavesYouWellRested(GameTestHelper helper) {
        SleepInDarknessGameTests.darkNightLeavesYouWellRested(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void restlessNightSlowsYouDown(GameTestHelper helper) {
        SleepInDarknessGameTests.restlessNightSlowsYouDown(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void restlessNightBringsPhantoms(GameTestHelper helper) {
        SleepInDarknessGameTests.restlessNightBringsPhantoms(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void sleepQualitySettings(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepQualitySettings(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void bedTooltipBlamesTheMoon(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipBlamesTheMoon(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void lightSourceSparkles(GameTestHelper helper) {
        SleepInDarknessGameTests.lightSourceSparkles(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void noBedTooltipWhereBedsBlowUp(GameTestHelper helper) {
        SleepInDarknessGameTests.noBedTooltipWhereBedsBlowUp(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void rainHidesTheMoonAllNight(GameTestHelper helper) {
        SleepInDarknessGameTests.rainHidesTheMoonAllNight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void messageCountsTheOtherLights(GameTestHelper helper) {
        SleepInDarknessGameTests.messageCountsTheOtherLights(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void stoppedTimeNeverGetsDark(GameTestHelper helper) {
        SleepInDarknessGameTests.stoppedTimeNeverGetsDark(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void stoppedTimeBedTooltip(GameTestHelper helper) {
        SleepInDarknessGameTests.stoppedTimeBedTooltip(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public static void messageNamesTheSky(GameTestHelper helper) {
        SleepInDarknessGameTests.messageNamesTheSky(helper);
    }
}
