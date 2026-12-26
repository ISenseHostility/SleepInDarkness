package tech.jarno.sleep_in_darkness.fabric.mixin;

import net.minecraft.server.level.ServerLevel;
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
    @ModifyArg(method = "tick", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"))
    private long sleep_in_darkness$sleepUntilNightfall(long wakeUpTime) {
        ServerLevel level = (ServerLevel) (Object) this;
        return DaySleep.skipsTheDay(level) ? DaySleep.nextNightfall(level.getDayTime()) : wakeUpTime;
    }
}
