package tech.jarno.sleep_in_darkness.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.jarno.sleep_in_darkness.event.DaySleep;

@Mixin(Player.class)
public abstract class PlayerMixin {

    /** Lets players who went to bed by day stay there, where the game would wake them on the next tick. */
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/attribute/BedRule;canSleep(Lnet/minecraft/world/level/Level;)Z"))
    private boolean sleep_in_darkness$stayInBedByDay(boolean canSleep) {
        Player player = (Player) (Object) this;
        return canSleep || player.getSleepingPos().filter(bedPos -> DaySleep.allows(player, bedPos)).isPresent();
    }
}
