package tech.jarno.sleep_in_darkness.light;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;

import java.util.Optional;

/**
 * The light rule: whether a bed is dark enough to fall asleep in. The server runs it when a player tries to sleep and,
 * with lightWakesYouUp on, while they sleep. The player's game runs it for the bed tooltip, with the limits the server
 * synced to it.
 */
public final class LightCheck {

    /** Light levels run from 0 to 15. */
    public static final int MAX_LIGHT = 15;

    /** How much a clear night dims the sky light: from 15 to 4. */
    public static final int NIGHT_SKY_DARKEN = 11;

    /**
     * With moonPhasesMatter on, how bright the moon is, in tenths of the full moon's light. The phases start at the full
     * moon, the way the game counts them.
     */
    private static final int[] MOONLIGHT = {10, 8, 5, 3, 0, 3, 5, 8};
    private static final int FULL_MOON = 0;

    public enum Verdict {
        /** The bed is in the {@code ignores_light} block tag, like a hammock or a coffin. */
        BED_IGNORES_LIGHT(true),
        /** The bed is in a dimension whose type is in the {@code ignores_light} dimension type tag. */
        DIMENSION_IGNORES_LIGHT(true),
        DARK_ENOUGH(true),
        /** Too bright, but the sleeper wears an item from the {@code sleep_masks} item tag. */
        WEARING_SLEEP_MASK(true),
        /** Too bright now, but only because the sun is still up. {@link #preview} and {@link #attempt} give this one. */
        DARK_ENOUGH_AT_NIGHT(false),
        /** Too bright because of the full moon, with moonPhasesMatter on. Only {@link #preview} gives this one. */
        TOO_BRIGHT_UNDER_FULL_MOON(false),
        /** The same for any other moon that makes the night brighter. Only {@link #preview} gives this one. */
        TOO_BRIGHT_IN_MOONLIGHT(false),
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

    /** What in the sky makes a bed too bright. */
    public enum Sky {
        SKY,
        /** With moonPhasesMatter on, a moon that makes the night brighter. */
        MOON,
        FULL_MOON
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

    /**
     * What the sleeper brings to bed that matters for the light.
     *
     * @param heldLight the light level of what they hold, or 0 if held lights don't count
     * @param sleepMask whether they wear a sleep mask
     */
    public record Sleeper(int heldLight, boolean sleepMask) {
        public static final Sleeper EMPTY_HANDED = new Sleeper(0, false);

        static Sleeper of(Player player, SleepInDarknessConfig config) {
            return new Sleeper(config.heldLightKeepsYouAwake ? LightCheck.heldLight(player) : 0, wearsSleepMask(player));
        }
    }

    /** Checks the bed at {@code bedPos} (its head) for this player, with the active config. */
    public static Result check(Player player, BlockPos bedPos) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        Level level = player.level();
        return check(level, bedPos, Sleeper.of(player, config), config, skyDarken(level, config));
    }

    /**
     * The check for a player who tries to sleep in the bed at {@code bedPos}. It's the same as {@link #check}, but if the
     * bed will be dark enough once the sun is down, the verdict says so. The light is still the light there is now.
     */
    public static Result attempt(Player player, BlockPos bedPos) {
        Result now = check(player, bedPos);
        if (now.canSleep() || preview(player, bedPos).verdict() != Verdict.DARK_ENOUGH_AT_NIGHT) {
            return now;
        }
        return new Result(Verdict.DARK_ENOUGH_AT_NIGHT, now.light(), now.limit());
    }

    /** Whether it's always the same time of day here, so that it never gets dark and there's no use in waiting. */
    private static boolean timeStandsStill(Level level) {
        return level.dimensionType().hasFixedTime() || !level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
    }

    /**
     * Checks the bed at {@code bedPos} for a player who's asleep in it. Only block light counts, so the sunrise doesn't
     * wake them, and neither does what they hold, since that didn't keep them awake either.
     */
    public static Result checkAsleep(Player player, BlockPos bedPos) {
        return checkAsleep(player.level(), bedPos, wearsSleepMask(player), SleepInDarkness.config());
    }

    public static Result checkAsleep(Level level, BlockPos bedPos, boolean sleepMask, SleepInDarknessConfig config) {
        // Darkening the sky all the way leaves only the block light.
        return check(level, bedPos, new Sleeper(0, sleepMask), config, MAX_LIGHT);
    }

    /**
     * The check for the bed tooltip. Until the sun is all the way down, a bed that's too bright is checked again with the
     * sky as dark as it will be at night, unless the night never comes. If the moon is what makes it too bright, the
     * verdict says so.
     */
    public static Result preview(Player player, BlockPos bedPos) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        Level level = player.level();
        if (skyDarken(level) < NIGHT_SKY_DARKEN && timeStandsStill(level)) {
            return check(player, bedPos);
        }
        // The same as Level#isDay(), which is as outdated as the sky darkening on the player's side.
        boolean day = !level.dimensionType().hasFixedTime() && skyDarken(level) < 4;
        return preview(level, bedPos, Sleeper.of(player, config), config, day, skyDarken(level, config),
                level.getMoonPhase());
    }

    public static Result preview(Level level, BlockPos bedPos, Sleeper sleeper, SleepInDarknessConfig config,
                                 boolean day, int skyDarken, int moonPhase) {
        Result now = check(level, bedPos, sleeper, config, skyDarken);
        // If you can't sleep by day, a sleep mask only helps if the bed is still too bright at night.
        boolean canSleep = now.canSleep()
                && !(day && !config.sleepThroughTheDay && now.verdict() == Verdict.WEARING_SLEEP_MASK);
        if (canSleep || skyDarken >= NIGHT_SKY_DARKEN) {
            return now;
        }

        int nightSkyDarken = nightSkyDarken(moonPhase, false, config);
        Result tonight = check(level, bedPos, sleeper, config, nightSkyDarken);
        if (tonight.verdict() == Verdict.DARK_ENOUGH) {
            return new Result(Verdict.DARK_ENOUGH_AT_NIGHT, tonight.light(), tonight.limit());
        }
        boolean tooBright = tonight.verdict() == Verdict.TOO_BRIGHT || tonight.verdict() == Verdict.TOO_MUCH_SKY_LIGHT;
        if (tooBright && nightSkyDarken < NIGHT_SKY_DARKEN
                && check(level, bedPos, Sleeper.EMPTY_HANDED, config, MAX_LIGHT).canSleep()) {
            // Without any light from the sky it would be dark enough, so it's not the lamps.
            Verdict moon = moonPhase == FULL_MOON ? Verdict.TOO_BRIGHT_UNDER_FULL_MOON : Verdict.TOO_BRIGHT_IN_MOONLIGHT;
            return new Result(moon, tonight.light(), tonight.limit());
        }
        return tonight;
    }

    /**
     * What in the sky keeps the player awake who got this {@code result} for the bed at {@code bedPos}. Empty if it's
     * something else, like a lamp, or if the bed only has to wait for the night.
     */
    public static Optional<Sky> brightSky(Level level, BlockPos bedPos, Result result, SleepInDarknessConfig config) {
        boolean tooBright = result.verdict() == Verdict.TOO_BRIGHT || result.verdict() == Verdict.TOO_MUCH_SKY_LIGHT;
        if (!tooBright || !checkAsleep(level, bedPos, false, config).canSleep()) {
            return Optional.empty();
        }
        // Until the sun is all the way down, it's not the moon.
        if (skyDarken(level) < NIGHT_SKY_DARKEN || skyDarken(level, config) >= NIGHT_SKY_DARKEN) {
            return Optional.of(Sky.SKY);
        }
        return Optional.of(level.getMoonPhase() == FULL_MOON ? Sky.FULL_MOON : Sky.MOON);
    }

    /**
     * The light level at the bed at {@code bedPos} at night, whether or not it matters there. That's as bright as a clear
     * night gets, or while it rains, one with the moon behind the clouds.
     */
    public static int nightLight(Level level, BlockPos bedPos, SleepInDarknessConfig config) {
        return level.getMaxLocalRawBrightness(bedPos, nightSkyDarken(level.getMoonPhase(), level.isRaining(), config));
    }

    /** The light level at the bed at {@code bedPos} right now, whether or not it matters there. */
    public static int currentLight(Level level, BlockPos bedPos, SleepInDarknessConfig config) {
        return level.getMaxLocalRawBrightness(bedPos, skyDarken(level, config));
    }

    /** Whether the light can disturb this player in the bed at {@code bedPos}. A sleep mask keeps it out. */
    public static boolean lightMatters(Player player, BlockPos bedPos) {
        return !wearsSleepMask(player) && appliesTo(player.level(), bedPos);
    }

    /** Whether the bed at {@code bedPos} has to be dark: neither it nor its dimension is in an {@code ignores_light} tag. */
    public static boolean appliesTo(Level level, BlockPos bedPos) {
        return !level.dimensionTypeRegistration().is(SleepInDarkness.DIMENSION_IGNORES_LIGHT)
                && !level.getBlockState(bedPos).is(SleepInDarkness.IGNORES_LIGHT);
    }

    /** Checks the bed at {@code bedPos} for this sleeper, with the sky light dimmed by {@code skyDarken}. */
    public static Result check(Level level, BlockPos bedPos, Sleeper sleeper, SleepInDarknessConfig config, int skyDarken) {
        // Checked before the bed, which would load the chunk if nothing else has.
        if (level.dimensionTypeRegistration().is(SleepInDarkness.DIMENSION_IGNORES_LIGHT)) {
            return new Result(Verdict.DIMENSION_IGNORES_LIGHT, 0, 0);
        }
        // Beds in this tag, like the hammocks from Comforts and Sleep Tight, are made for napping by day, so the light
        // rule doesn't apply to them.
        if (level.getBlockState(bedPos).is(SleepInDarkness.IGNORES_LIGHT)) {
            return new Result(Verdict.BED_IGNORES_LIGHT, 0, 0);
        }

        Result result = checkLight(level, bedPos, sleeper.heldLight(), config, skyDarken);
        return !result.canSleep() && sleeper.sleepMask()
                ? new Result(Verdict.WEARING_SLEEP_MASK, result.light(), result.limit())
                : result;
    }

    private static Result checkLight(Level level, BlockPos bedPos, int heldLight, SleepInDarknessConfig config, int skyDarken) {
        // The brighter of block light and sky light, with the sky dimmed for the time of day and the weather.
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

    /** How much the sky light is dimmed right now, by the time of day, the weather and, if it matters, the moon. */
    private static int skyDarken(Level level, SleepInDarknessConfig config) {
        int skyDarken = skyDarken(level);
        return config.moonPhasesMatter ? withMoon(skyDarken, level.getMoonPhase(), level.isRaining(), config) : skyDarken;
    }

    /** How much the sky light is dimmed once the sun is all the way down, tonight if it's day. */
    private static int nightSkyDarken(int moonPhase, boolean raining, SleepInDarknessConfig config) {
        return config.moonPhasesMatter ? withMoon(NIGHT_SKY_DARKEN, moonPhase, raining, config) : NIGHT_SKY_DARKEN;
    }

    /**
     * The sky darkening with the light of the moon in this phase, from 0 for the full moon to 7. Until the sun is all
     * the way down, the brighter of the two counts. Clouds hide the moon, so in the rain it never makes the night
     * brighter than usual.
     */
    public static int withMoon(int skyDarken, int moonPhase, boolean raining, SleepInDarknessConfig config) {
        int moonlight = Math.round(limit(config.fullMoonLightLevel) * MOONLIGHT[moonPhase] / 10f);
        if (raining) {
            moonlight = Math.min(moonlight, MAX_LIGHT - NIGHT_SKY_DARKEN);
        }
        int sunlight = skyDarken < NIGHT_SKY_DARKEN ? MAX_LIGHT - skyDarken : 0;
        return MAX_LIGHT - Math.max(sunlight, moonlight);
    }

    /** A configured light level outside 0 to 15 is treated as the nearest end. */
    public static int limit(int configuredLevel) {
        return Math.max(0, Math.min(MAX_LIGHT, configuredLevel));
    }

    /** The brightest light the player holds in either hand: the light the held block or lava gives off when placed. */
    public static int heldLight(Player player) {
        int light = 0;
        for (InteractionHand hand : InteractionHand.values()) {
            light = Math.max(light, lightOf(player.getItemInHand(hand)));
        }
        return light;
    }

    private static boolean wearsSleepMask(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(SleepInDarkness.SLEEP_MASKS);
    }

    // Forge and NeoForge deprecate this in favour of a version that takes the block's position, but a held block has none.
    @SuppressWarnings("deprecation")
    private static int lightOf(ItemStack stack) {
        if (stack.is(Items.LAVA_BUCKET)) {
            return Blocks.LAVA.defaultBlockState().getLightEmission();
        }
        return stack.getItem() instanceof BlockItem blockItem
                ? blockItem.getBlock().defaultBlockState().getLightEmission()
                : 0;
    }

    private LightCheck() {
    }
}
