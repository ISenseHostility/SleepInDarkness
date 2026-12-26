package tech.jarno.sleep_in_darkness.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.world.InteractionResult;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.event.DaySleep;
import tech.jarno.sleep_in_darkness.event.GameEvents;

public class FabricSleepInDarkness implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initialize(SleepInDarkness.MOD_ID, EmptyLoadContext.INSTANCE, SleepInDarkness::initialize);

        EntitySleepEvents.ALLOW_SLEEPING.register(GameEvents::onAttemptSleep);
        // Lets players go to bed by day, and stay there.
        EntitySleepEvents.ALLOW_SLEEP_TIME.register((player, bedPos, isNight) ->
                !isNight && DaySleep.allows(player, bedPos) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }
}
