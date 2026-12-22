package tech.jarno.sleep_in_darkness.forge.mixin;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.sleep_in_darkness.event.GameEvents;

/**
 * Runs the light check where the other loaders do. Forge's PlayerSleepInBedEvent fires before vanilla looks at the
 * attempt, so refusing it there would keep a bright bed from becoming the respawn point, and would say it's too bright
 * by day instead of that you can only sleep at night. The server's player only gets to this method once vanilla and the
 * listeners of that event have allowed the attempt.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
    private void sleep_in_darkness$checkLight(AbstractBedBlock bedBlock, BlockState bedState, BedRule bedRule, BlockPos bedPos,
                                              CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> info) {
        Player.BedSleepingProblem problem = GameEvents.onAttemptSleep((Player) (Object) this, bedPos);
        if (problem != null) {
            info.setReturnValue(Either.left(problem));
        }
    }
}
