package tech.jarno.sleep_in_darkness.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import tech.jarno.sleep_in_darkness.event.DaySleep;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    /** Tells the players on a server that they're sleeping through the day, not the night. Only a text, so not required. */
    @ModifyArg(method = "announceSleepStatus", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;displayClientMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private Component sleep_in_darkness$nameTheDay(Component message) {
        return DaySleep.sleepStatus((ServerLevel) (Object) this, message);
    }
}
