package tech.jarno.sleep_in_darkness.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.sleep_in_darkness.event.DaySleep;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    /** Lets players go to bed by day. Everything else that can keep them awake, like monsters nearby, still counts. */
    @ModifyExpressionValue(method = "startSleepInBed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/attribute/BedRule;canSleep(Lnet/minecraft/world/level/Level;)Z"))
    private boolean sleep_in_darkness$goToBedByDay(boolean canSleep, @Local(argsOnly = true) BlockPos bedPos) {
        return canSleep || DaySleep.allows((ServerPlayer) (Object) this, bedPos);
    }
}
