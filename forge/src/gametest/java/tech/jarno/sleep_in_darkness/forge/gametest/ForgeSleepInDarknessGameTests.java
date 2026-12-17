package tech.jarno.sleep_in_darkness.forge.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.gametest.SleepInDarknessGameTests;

/**
 * A test-only mod that hooks the shared GameTests into Forge. Forge only registers test functions, so the
 * tests themselves are declared as data in data/sleep_in_darkness/test_instance, one file per entry in
 * {@link SleepInDarknessGameTests#TESTS}.
 */
@Mod(ForgeSleepInDarknessGameTests.MOD_ID)
public final class ForgeSleepInDarknessGameTests {

    public static final String MOD_ID = "sleep_in_darkness_gametest";

    public ForgeSleepInDarknessGameTests(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(event ->
                event.register(Registries.TEST_FUNCTION, helper -> {
                    for (SleepInDarknessGameTests.TestCase test : SleepInDarknessGameTests.TESTS) {
                        helper.register(SleepInDarkness.id(test.name()), test.function());
                    }
                }));

        // Forge's game test server skips the server starting step, which sets up Forge's permission API. Balm checks
        // command permissions through that API when a mock player joins, so run the step like a normal server would.
        ServerAboutToStartEvent.BUS.addListener(event -> ServerLifecycleHooks.handleServerStarting(event.getServer()));

        // Stands in for another mod that refuses sleep for its own reasons.
        PlayerSleepInBedEvent.BUS.addListener(Priority.HIGHEST, ForgeSleepInDarknessGameTests::onAttemptSleep);
    }

    private static void onAttemptSleep(PlayerSleepInBedEvent event) {
        if (SleepInDarknessGameTests.otherModRefuses) {
            event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
        }
    }
}
