package tech.jarno.sleep_in_darkness.light;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;

/**
 * The light rule: whether a bed is dark enough to fall asleep in. The server runs it when a player tries to sleep, and
 * the player's game runs it for the bed tooltip, with the limits the server synced to it.
 */
public final class LightCheck {

    /** Light levels run from 0 to 15. */
    public static final int MAX_LIGHT = 15;

    public enum Verdict {
        /** The bed is in the {@code ignores_light} block tag, like a hammock or a coffin. */
        BED_IGNORES_LIGHT(true),
        /** The bed is in a dimension whose type is in the {@code ignores_light} dimension type tag. */
        DIMENSION_IGNORES_LIGHT(true),
        DARK_ENOUGH(true),
        /** The light level, the brighter of block light and sky light, is above {@code maxLightLevel}. */
        TOO_BRIGHT(false),
        /** The block light is above {@code maxBlockLightLevel}. */
        TOO_MUCH_BLOCK_LIGHT(false),
        /** The sky light is above {@code maxSkyLightLevel}. */
        TOO_MUCH_SKY_LIGHT(false),
        /** The bed is dark enough, but not with the light the player is holding. */
        HOLDING_LIGHT(false);

        private final boolean canSleep;

        Verdict(boolean canSleep) {
            this.canSleep = canSleep;
        }

        public boolean canSleep() {
            return canSleep;
        }
    }

    /**
     * The verdict, with the light level it's based on and the limit it was held against. For a bed that's dark enough
     * these are the light and limit with the least room between them. Both are 0 when the light doesn't matter.
     */
    public record Result(Verdict verdict, int light, int limit) {
        public boolean canSleep() {
            return verdict.canSleep();
        }
    }

    /** Checks the bed at {@code bedPos} (its head) for this player, with the active config. */
    public static Result check(Player player, BlockPos bedPos) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        int heldLight = config.heldLightKeepsYouAwake ? heldLight(player) : 0;
        return check(player.level(), bedPos, heldLight, config);
    }

    /** Checks the bed at {@code bedPos}, counting a light of {@code heldLight} in the sleeper's hands. */
    public static Result check(Level level, BlockPos bedPos, int heldLight, SleepInDarknessConfig config) {
        // Checked before the bed, which would load the chunk if nothing else has.
        if (level.dimensionTypeRegistration().is(SleepInDarkness.DIMENSION_IGNORES_LIGHT)) {
            return new Result(Verdict.DIMENSION_IGNORES_LIGHT, 0, 0);
        }
        // Beds in this tag, like the hammocks from Comforts and Sleep Tight, are made for napping by day, so the light
        // rule doesn't apply to them.
        if (level.getBlockState(bedPos).is(SleepInDarkness.IGNORES_LIGHT)) {
            return new Result(Verdict.BED_IGNORES_LIGHT, 0, 0);
        }

        // The brighter of block light and sky light, with the sky dimmed for the time of day and the weather.
        int skyDarken = skyDarken(level);
        int light = level.getMaxLocalRawBrightness(bedPos, skyDarken);
        int blockLight = level.getBrightness(LightLayer.BLOCK, bedPos);
        int skyLight = Math.max(0, level.getBrightness(LightLayer.SKY, bedPos) - skyDarken);

        Result bed = compare(light, blockLight, skyLight, config);
        if (!bed.canSleep() || heldLight <= blockLight) {
            return bed;
        }

        // The sleeper takes the light into bed with them, so it adds to the block light right at the bed.
        Result holding = compare(Math.max(light, heldLight), heldLight, skyLight, config);
        return holding.canSleep() ? holding : new Result(Verdict.HOLDING_LIGHT, holding.light(), holding.limit());
    }

    private static Result compare(int light, int blockLight, int skyLight, SleepInDarknessConfig config) {
        int maxLight = limit(config.maxLightLevel);
        int maxBlockLight = limit(config.maxBlockLightLevel);
        int maxSkyLight = limit(config.maxSkyLightLevel);

        if (light > maxLight) {
            return new Result(Verdict.TOO_BRIGHT, light, maxLight);
        }
        if (blockLight > maxBlockLight) {
            return new Result(Verdict.TOO_MUCH_BLOCK_LIGHT, blockLight, maxBlockLight);
        }
        if (skyLight > maxSkyLight) {
            return new Result(Verdict.TOO_MUCH_SKY_LIGHT, skyLight, maxSkyLight);
        }

        // Report the limit with the least room left, which shows how close the bed is to being too bright.
        Result closest = new Result(Verdict.DARK_ENOUGH, light, maxLight);
        if (maxBlockLight - blockLight < closest.limit() - closest.light()) {
            closest = new Result(Verdict.DARK_ENOUGH, blockLight, maxBlockLight);
        }
        if (maxSkyLight - skyLight < closest.limit() - closest.light()) {
            closest = new Result(Verdict.DARK_ENOUGH, skyLight, maxSkyLight);
        }
        return closest;
    }

    /**
     * How much the time of day and the weather dim the sky light. The server works it out every tick, but the player's
     * game only when it loads the level, so on the player's side, for the bed tooltip, work it out here.
     */
    private static int skyDarken(Level level) {
        return level.isClientSide() ? computeSkyDarken(level) : level.getSkyDarken();
    }

    /** Works out the sky darkening the way {@link Level#updateSkyBrightness()} does. */
    public static int computeSkyDarken(Level level) {
        double rain = 1.0 - level.getRainLevel(1.0F) * 5.0F / 16.0;
        double thunder = 1.0 - level.getThunderLevel(1.0F) * 5.0F / 16.0;
        double daylight = 0.5 + 2.0 * Mth.clamp(Mth.cos(level.getTimeOfDay(1.0F) * (float) (Math.PI * 2)), -0.25, 0.25);
        return (int) ((1.0 - daylight * rain * thunder) * 11.0);
    }

    /** A configured limit outside 0 to 15 is treated as the nearest end. */
    private static int limit(int configuredLimit) {
        return Math.max(0, Math.min(MAX_LIGHT, configuredLimit));
    }

    /** The brightest light the player holds in either hand: the light the held block gives off when placed. */
    public static int heldLight(Player player) {
        int light = 0;
        for (InteractionHand hand : InteractionHand.values()) {
            light = Math.max(light, lightOf(player.getItemInHand(hand)));
        }
        return light;
    }

    // Forge and NeoForge deprecate this in favour of a version that takes the block's position, but a held block has none.
    @SuppressWarnings("deprecation")
    private static int lightOf(ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem
                ? blockItem.getBlock().defaultBlockState().getLightEmission()
                : 0;
    }

    private LightCheck() {
    }
}
