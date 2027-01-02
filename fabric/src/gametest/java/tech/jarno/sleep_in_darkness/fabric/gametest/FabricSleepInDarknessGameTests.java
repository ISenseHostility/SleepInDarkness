package tech.jarno.sleep_in_darkness.fabric.gametest;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import tech.jarno.sleep_in_darkness.gametest.SleepInDarknessGameTests;

/** Registers the shared game tests on Fabric. Only part of the gametest source set, so never shipped. */
public class FabricSleepInDarknessGameTests implements ModInitializer {

    private static final String STRUCTURE = SleepInDarknessGameTests.STRUCTURE;
    private static final int MAX_TICKS = SleepInDarknessGameTests.MAX_TICKS;
    private static final int MAX_TICKS_BY_DAY = SleepInDarknessGameTests.MAX_TICKS_BY_DAY;

    @Override
    public void onInitialize() {
        // Stands in for another mod that refuses sleep, for the other_mods_can_still_refuse test.
        EntitySleepEvents.ALLOW_SLEEPING.register((player, sleepingPos) ->
                SleepInDarknessGameTests.otherModRefuses ? Player.BedSleepingProblem.OTHER_PROBLEM : null);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void sleepsInTheDark(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepsInTheDark(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void brightBedKeepsYouAwake(GameTestHelper helper) {
        SleepInDarknessGameTests.brightBedKeepsYouAwake(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void lightLimitIsInclusive(GameTestHelper helper) {
        SleepInDarknessGameTests.lightLimitIsInclusive(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void blockLightLimit(GameTestHelper helper) {
        SleepInDarknessGameTests.blockLightLimit(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void skyLightLimit(GameTestHelper helper) {
        SleepInDarknessGameTests.skyLightLimit(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void outOfRangeLimitsAreClamped(GameTestHelper helper) {
        SleepInDarknessGameTests.outOfRangeLimitsAreClamped(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void otherModsCanStillRefuse(GameTestHelper helper) {
        SleepInDarknessGameTests.otherModsCanStillRefuse(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void heldLightKeepsYouAwake(GameTestHelper helper) {
        SleepInDarknessGameTests.heldLightKeepsYouAwake(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void darkRoomLetsYouSleepByDay(GameTestHelper helper) {
        SleepInDarknessGameTests.darkRoomLetsYouSleepByDay(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void daylightKeepsYouAwake(GameTestHelper helper) {
        SleepInDarknessGameTests.daylightKeepsYouAwake(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void daylightTellsYouToWait(GameTestHelper helper) {
        SleepInDarknessGameTests.daylightTellsYouToWait(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void monstersKeepYouAwakeByDay(GameTestHelper helper) {
        SleepInDarknessGameTests.monstersKeepYouAwakeByDay(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void gettingUpOnTime(GameTestHelper helper) {
        SleepInDarknessGameTests.gettingUpOnTime(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void restlessDayBringsPhantoms(GameTestHelper helper) {
        SleepInDarknessGameTests.restlessDayBringsPhantoms(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS_BY_DAY, batch = "day")
    public void sleepsThroughTheDay(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepsThroughTheDay(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void dimensionTagSkipsTheCheck(GameTestHelper helper) {
        SleepInDarknessGameTests.dimensionTagSkipsTheCheck(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void bedTooltipShowsTheLight(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipShowsTheLight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void bedTooltipNamesTheLightSource(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipNamesTheLightSource(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void messageNamesTheLightSource(GameTestHelper helper) {
        SleepInDarknessGameTests.messageNamesTheLightSource(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void lightBehindALampIsNotNamed(GameTestHelper helper) {
        SleepInDarknessGameTests.lightBehindALampIsNotNamed(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void textsMatchTheTranslations(GameTestHelper helper) {
        SleepInDarknessGameTests.textsMatchTheTranslations(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void configIsSyncedToPlayers(GameTestHelper helper) {
        SleepInDarknessGameTests.configIsSyncedToPlayers(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, batch = SleepInDarknessGameTests.SKY_DARKEN_BATCH)
    public void skyDarkenMatchesTheServer(GameTestHelper helper) {
        SleepInDarknessGameTests.skyDarkenMatchesTheServer(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void brightBedSetsYourSpawn(GameTestHelper helper) {
        SleepInDarknessGameTests.brightBedSetsYourSpawn(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void sleepMaskLetsYouSleep(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepMaskLetsYouSleep(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void lightWakesYouUp(GameTestHelper helper) {
        SleepInDarknessGameTests.lightWakesYouUp(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void moonlightDoesNotWakeYou(GameTestHelper helper) {
        SleepInDarknessGameTests.moonlightDoesNotWakeYou(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void bedTooltipByDayShowsTheNight(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipByDayShowsTheNight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void messageShowsTheLightIfAsked(GameTestHelper helper) {
        SleepInDarknessGameTests.messageShowsTheLightIfAsked(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void moonPhasesChangeTheNight(GameTestHelper helper) {
        SleepInDarknessGameTests.moonPhasesChangeTheNight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void darkNightLeavesYouWellRested(GameTestHelper helper) {
        SleepInDarknessGameTests.darkNightLeavesYouWellRested(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void restlessNightSlowsYouDown(GameTestHelper helper) {
        SleepInDarknessGameTests.restlessNightSlowsYouDown(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void restlessNightBringsPhantoms(GameTestHelper helper) {
        SleepInDarknessGameTests.restlessNightBringsPhantoms(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void sleepQualitySettings(GameTestHelper helper) {
        SleepInDarknessGameTests.sleepQualitySettings(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void bedTooltipBlamesTheMoon(GameTestHelper helper) {
        SleepInDarknessGameTests.bedTooltipBlamesTheMoon(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void lightSourceSparkles(GameTestHelper helper) {
        SleepInDarknessGameTests.lightSourceSparkles(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void noBedTooltipWhereBedsBlowUp(GameTestHelper helper) {
        SleepInDarknessGameTests.noBedTooltipWhereBedsBlowUp(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void rainHidesTheMoonAllNight(GameTestHelper helper) {
        SleepInDarknessGameTests.rainHidesTheMoonAllNight(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void messageCountsTheOtherLights(GameTestHelper helper) {
        SleepInDarknessGameTests.messageCountsTheOtherLights(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void stoppedTimeNeverGetsDark(GameTestHelper helper) {
        SleepInDarknessGameTests.stoppedTimeNeverGetsDark(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void stoppedTimeBedTooltip(GameTestHelper helper) {
        SleepInDarknessGameTests.stoppedTimeBedTooltip(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS, skyAccess = true)
    public void messageNamesTheSky(GameTestHelper helper) {
        SleepInDarknessGameTests.messageNamesTheSky(helper);
    }
}
