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
}
