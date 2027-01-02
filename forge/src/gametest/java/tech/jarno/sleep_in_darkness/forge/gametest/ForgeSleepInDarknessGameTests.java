package tech.jarno.sleep_in_darkness.forge.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.GameTestPrefix;
import net.minecraftforge.server.ServerLifecycleHooks;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.gametest.SleepInDarknessGameTests;

/**
 * A test-only mod that registers the shared game tests on Forge. Only part of the gametest source set, so never
 * shipped. Templates with a namespace, like sleep_in_darkness:empty, are used as they are. The prefix makes the test
 * names start with sleep_in_darkness, which is what forge.enabledGameTestNamespaces lets through.
 */
@Mod(ForgeSleepInDarknessGameTests.MOD_ID)
@GameTestPrefix(SleepInDarkness.MOD_ID)
public class ForgeSleepInDarknessGameTests {

    public static final String MOD_ID = "sleep_in_darkness_gametest";
    private static final String STRUCTURE = SleepInDarknessGameTests.STRUCTURE;
    private static final int MAX_TICKS = SleepInDarknessGameTests.MAX_TICKS;
    private static final int MAX_TICKS_BY_DAY = SleepInDarknessGameTests.MAX_TICKS_BY_DAY;

    public ForgeSleepInDarknessGameTests(FMLJavaModLoadingContext context) {
        context.getModEventBus().addListener((RegisterGameTestsEvent event) -> event.register(ForgeSleepInDarknessGameTests.class));

        // Forge's game test server skips the server starting step, which sets up Forge's permission API. Balm checks
        // command permissions through that API when a mock player joins, so run the step like a normal server would.
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> ServerLifecycleHooks.handleServerStarting(event.getServer()));

        // Stands in for another mod that refuses sleep, for the other_mods_can_still_refuse test.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (PlayerSleepInBedEvent event) -> {
            if (SleepInDarknessGameTests.otherModRefuses) {
                event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
            }
        });
    }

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
