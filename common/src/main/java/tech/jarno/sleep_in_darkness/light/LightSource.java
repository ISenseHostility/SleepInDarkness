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
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.phys.Vec3;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

/**
 * Finds the blocks whose light makes a bed too bright, so the message and the bed tooltip can tell the player what to take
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
        return hasNoName(level.getBlockState(pos)) ? Optional.empty() : Optional.of(pos);
    }

    /**
     * Where all the blocks are that are bright enough by themselves to keep the bed at {@code bedPos} too bright, so all
     * the player has to take away. The one that {@link #find} finds comes first, then the others from bright to dim, as
     * seen from the bed. Empty in the same cases, but if only the brightest light has no useful name, the others do count.
     */
    public static List<BlockPos> findAll(Level level, BlockPos bedPos, SleepInDarknessConfig config) {
        if (LightCheck.checkAsleep(level, bedPos, false, config).canSleep()) {
            return List.of();
        }
        List<BlockPos> sources = tooBright(level, bedPos,
                Math.min(LightCheck.limit(config.maxLightLevel), LightCheck.limit(config.maxBlockLightLevel)));
        find(level, bedPos, config).ifPresent(brightest -> {
            sources.remove(brightest);
            sources.add(0, brightest);
        });
        return sources;
    }

    /** The name of the block at {@code pos}, which {@link #find} or {@link #findAll} found. */
    public static Component nameAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock().getName();
    }

    /** Makes the block at {@code pos} sparkle, so this player sees which one it is. Nobody else sees it. */
    public static void sparkle(ServerPlayer player, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        // Spread out a little wider than the block, so that a solid one doesn't hide them.
        player.serverLevel().sendParticles(player, ParticleTypes.END_ROD, false, center.x, center.y, center.z, 20, 0.4, 0.4, 0.4, 0.02);
    }

    /**
     * Goes from the bed against the direction of the light, and keeps track of how much light gets lost on the way from
     * each spot to the bed, the way the game's light engine counts it. A block that gives off more than that and the limit
     * together is too bright.
     */
    @SuppressWarnings("deprecation")
    private static List<BlockPos> tooBright(Level level, BlockPos bedPos, int limit) {
        Map<BlockPos, Integer> losses = new HashMap<>();
        Map<BlockPos, Integer> sources = new HashMap<>();
        PriorityQueue<Spot> queue = new PriorityQueue<>(Comparator.comparingInt(Spot::loss));
        queue.add(new Spot(bedPos.immutable(), 0));
        while (!queue.isEmpty()) {
            Spot spot = queue.remove();
            BlockPos pos = spot.pos();
            // Where it's too dark already, no light passes that is still too bright at the bed. That also keeps this away from
            // chunks that aren't loaded.
            if (level.getBrightness(LightLayer.BLOCK, pos) <= limit + spot.loss() || losses.putIfAbsent(pos, spot.loss()) != null) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            int light = state.getLightEmission() - spot.loss();
            if (light > limit && !hasNoName(state)) {
                sources.put(pos, light);
            }
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = pos.relative(direction);
                if (!losses.containsKey(neighbor)) {
                    int loss = lossBetween(level, neighbor, pos, direction.getOpposite());
                    queue.add(new Spot(neighbor, spot.loss() + loss));
                }
            }
        }
        return sources.entrySet().stream()
                .sorted(Map.Entry.<BlockPos, Integer>comparingByValue().reversed()
                        .thenComparing(source -> source.getKey().distSqr(bedPos))
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /** A spot, and how much light gets lost between there and the bed. */
    private record Spot(BlockPos pos, int loss) {
    }

    /** How much dimmer light gets on its way from one spot to the one next to it. */
    private static int lossBetween(Level level, BlockPos from, BlockPos to, Direction direction) {
        BlockState state = level.getBlockState(to);
        return Math.max(1, LightEngine.getLightBlockInto(level, level.getBlockState(from), from, state, to, direction,
                state.getLightBlock(level, to)));
    }

    /** Whether it's nothing the player can see. Some mods put the game's invisible light block next to things that glow. */
    private static boolean hasNoName(BlockState state) {
        return state.isAir() || state.is(Blocks.LIGHT);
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
