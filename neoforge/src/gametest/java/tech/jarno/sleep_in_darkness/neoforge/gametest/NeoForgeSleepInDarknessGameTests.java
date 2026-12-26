package tech.jarno.sleep_in_darkness.neoforge.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.gametest.SleepInDarknessGameTests;
import tech.jarno.sleep_in_darkness.gametest.SleepInDarknessGameTests.TestCase;

/** Registers the shared game tests on NeoForge. Only part of the gametest source set, so never shipped. */
@EventBusSubscriber(modid = SleepInDarkness.MOD_ID)
public class NeoForgeSleepInDarknessGameTests {

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> {
            for (TestCase test : SleepInDarknessGameTests.TESTS) {
                registry.register(SleepInDarkness.id(test.name()), test.function());
            }
        });
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> usual = event.registerEnvironment(SleepInDarkness.id("default"));
        Holder<TestEnvironmentDefinition<?>> day = event.registerEnvironment(SleepInDarknessGameTests.DAY);
        for (TestCase test : SleepInDarknessGameTests.TESTS) {
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(test.day() ? day : usual, Level.OVERWORLD,
                    SleepInDarknessGameTests.STRUCTURE,
                    test.day() ? SleepInDarknessGameTests.MAX_TICKS_BY_DAY : SleepInDarknessGameTests.MAX_TICKS, 0, true, Rotation.NONE,
                    false, 1, 1, test.skyAccess(), 0);
            ResourceKey<java.util.function.Consumer<net.minecraft.gametest.framework.GameTestHelper>> function =
                    ResourceKey.create(Registries.TEST_FUNCTION, SleepInDarkness.id(test.name()));
            event.registerTest(SleepInDarkness.id(test.name()), new FunctionGameTestInstance(function, data));
        }
    }

    /** Stands in for another mod that refuses sleep, for the other_mods_can_still_refuse test. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void refuseLikeAnotherMod(CanPlayerSleepEvent event) {
        if (SleepInDarknessGameTests.otherModRefuses) {
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        }
    }
}
