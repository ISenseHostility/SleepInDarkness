package tech.jarno.sleep_in_darkness.light;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;

import java.util.Optional;

/**
 * Finds the block whose light makes a bed too bright, so the message and the bed tooltip can tell the player what to take
 * away.
 */
public final class LightSource {

    /**
     * Where the block is that lights up the bed at {@code bedPos}. Empty if the block light there is within the limits,
     * so it's the sky or a held light that's too bright, or if the light comes from something without a useful name.
     */
    public static Optional<BlockPos> find(Level level, BlockPos bedPos, SleepInDarknessConfig config) {
        if (LightCheck.checkAsleep(level, bedPos, false, config).canSleep()) {
            return Optional.empty();
        }
        BlockPos pos = trace(level, bedPos);
        BlockState source = level.getBlockState(pos);
        // Some mods put the game's invisible light block next to things that glow.
        return source.isAir() || source.is(Blocks.LIGHT) ? Optional.empty() : Optional.of(pos);
    }

    /** The name of the block that {@link #find} found. */
    public static Component nameAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock().getName();
    }

    /** Makes the block at {@code pos} sparkle, so this player sees which one it is. Nobody else sees it. */
    public static void sparkle(ServerPlayer player, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        // Spread out a little wider than the block, so that a solid one doesn't hide them.
        player.level().sendParticles(player, ParticleTypes.END_ROD, false, false, center.x, center.y, center.z, 20, 0.4, 0.4, 0.4, 0.02);
    }

    /**
     * Follows the block light from {@code pos} to where it comes from. Light gets dimmer with every block, so the way
     * back leads from each spot to a brighter one next to it, until there's none. That takes 14 steps at most. It also ends
     * at a block that gives off all the light it has by itself: a solid one, like a furnace, can have a brighter light behind
     * it that doesn't get through.
     */
    private static BlockPos trace(Level level, BlockPos pos) {
        BlockPos next = pos;
        do {
            pos = next;
            next = isSource(level, pos) ? null : brighterNeighbor(level, pos);
        } while (next != null);
        return pos;
    }

    // Forge and NeoForge deprecate this in favour of a version that takes the block's position. For a light that only
    // that one knows about, the way back ends where nothing next to it is brighter.
    @SuppressWarnings("deprecation")
    private static boolean isSource(Level level, BlockPos pos) {
        int emission = level.getBlockState(pos).getLightEmission();
        return emission > 0 && emission >= level.getBrightness(LightLayer.BLOCK, pos);
    }

    /**
     * The spot next to {@code pos} that its light comes from, or null if there's no brighter one. If several are brighter,
     * it's the dimmest of them: light only drops by one per block, so a much brighter spot has something in between that
     * keeps its light out, like a slab.
     */
    private static BlockPos brighterNeighbor(Level level, BlockPos pos) {
        int light = level.getBrightness(LightLayer.BLOCK, pos);
        BlockPos brighter = null;
        int brighterLight = LightCheck.MAX_LIGHT + 1;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            int neighborLight = level.getBrightness(LightLayer.BLOCK, neighbor);
            if (neighborLight > light && neighborLight < brighterLight) {
                brighter = neighbor;
                brighterLight = neighborLight;
            }
        }
        return brighter;
    }

    private LightSource() {
    }
}
