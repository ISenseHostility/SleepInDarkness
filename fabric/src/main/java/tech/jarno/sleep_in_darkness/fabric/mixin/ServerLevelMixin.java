package tech.jarno.sleep_in_darkness.fabric.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ClockTimeMarkers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import tech.jarno.sleep_in_darkness.event.DaySleep;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    /**
     * Skips to nightfall instead of the morning when players sleep by day. Not required, since other mods that change
     * how the night passes may have replaced this call. Then the time is up to them.
     */
    @ModifyArg(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/clock/ServerClockManager;moveToTimeMarker(Lnet/minecraft/core/Holder;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/clock/ServerClockManager$MoveResult;"))
    private ResourceKey<ClockTimeMarker> sleep_in_darkness$sleepUntilNightfall(ResourceKey<ClockTimeMarker> wakeUpTime) {
        return DaySleep.skipsTheDay((ServerLevel) (Object) this) ? ClockTimeMarkers.NIGHT : wakeUpTime;
    }
}
