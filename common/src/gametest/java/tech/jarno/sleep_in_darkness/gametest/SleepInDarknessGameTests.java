package tech.jarno.sleep_in_darkness.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.schema.ConfiguredProperty;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.client.BedTooltip;
import tech.jarno.sleep_in_darkness.event.DaySleep;
import tech.jarno.sleep_in_darkness.event.GameEvents;
import tech.jarno.sleep_in_darkness.event.SleepQuality;
import tech.jarno.sleep_in_darkness.light.LightCheck;
import tech.jarno.sleep_in_darkness.light.LightCheck.Verdict;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Game tests for the light check. Each test builds a small stone room around a bed, sets the light in it and has a mock
 * player try to sleep there at midnight. Every loader registers the tests in {@link #TESTS} from its gametest source set.
 * Run them all with {@code ./gradlew runGameTestServer}.
 */
public final class SleepInDarknessGameTests {

    /** While true, the hook each loader registers for the tests refuses every sleep attempt, the way another mod could. */
    public static volatile boolean otherModRefuses;

    /** An empty 5x5x5 structure: the tests build everything themselves. */
    public static final Identifier STRUCTURE = SleepInDarkness.id("empty");
    public static final int MAX_TICKS = 200;
    /** The tests in {@link #DAY} get more time: the test server is in a hurry with so few of them, but the light isn't. */
    public static final int MAX_TICKS_BY_DAY = 2000;

    /** The test environment for tests that can't run next to the others, since they need the server's day. */
    public static final Identifier DAY = SleepInDarkness.id("day");

    /**
     * @param skyAccess whether the test needs the open sky above it
     * @param day       whether it has to run in {@link #DAY}, apart from the others
     */
    public record TestCase(String name, Consumer<GameTestHelper> function, boolean skyAccess, boolean day) {
        TestCase(String name, Consumer<GameTestHelper> function, boolean skyAccess) {
            this(name, function, skyAccess, false);
        }
    }

    public static final List<TestCase> TESTS = List.of(
            new TestCase("sleeps_in_the_dark", SleepInDarknessGameTests::sleepsInTheDark, false),
            new TestCase("bright_bed_keeps_you_awake", SleepInDarknessGameTests::brightBedKeepsYouAwake, false),
            new TestCase("bright_bed_sets_your_spawn", SleepInDarknessGameTests::brightBedSetsYourSpawn, false),
            new TestCase("light_limit_is_inclusive", SleepInDarknessGameTests::lightLimitIsInclusive, false),
            new TestCase("block_light_limit", SleepInDarknessGameTests::blockLightLimit, false),
            new TestCase("sky_light_limit", SleepInDarknessGameTests::skyLightLimit, true),
            new TestCase("out_of_range_limits_are_clamped", SleepInDarknessGameTests::outOfRangeLimitsAreClamped, false),
            new TestCase("other_mods_can_still_refuse", SleepInDarknessGameTests::otherModsCanStillRefuse, false),
            new TestCase("held_light_keeps_you_awake", SleepInDarknessGameTests::heldLightKeepsYouAwake, false),
            new TestCase("sleep_mask_lets_you_sleep", SleepInDarknessGameTests::sleepMaskLetsYouSleep, false),
            new TestCase("light_wakes_you_up", SleepInDarknessGameTests::lightWakesYouUp, false),
            new TestCase("moonlight_does_not_wake_you", SleepInDarknessGameTests::moonlightDoesNotWakeYou, true),
            new TestCase("moon_phases_change_the_night", SleepInDarknessGameTests::moonPhasesChangeTheNight, true),
            new TestCase("dark_night_leaves_you_well_rested", SleepInDarknessGameTests::darkNightLeavesYouWellRested, false),
            new TestCase("restless_night_slows_you_down", SleepInDarknessGameTests::restlessNightSlowsYouDown, false),
            new TestCase("restless_night_brings_phantoms", SleepInDarknessGameTests::restlessNightBringsPhantoms, false),
            new TestCase("sleep_quality_settings", SleepInDarknessGameTests::sleepQualitySettings, false),
            new TestCase("dark_room_lets_you_sleep_by_day", SleepInDarknessGameTests::darkRoomLetsYouSleepByDay, false),
            new TestCase("daylight_keeps_you_awake", SleepInDarknessGameTests::daylightKeepsYouAwake, true),
            new TestCase("daylight_tells_you_to_wait", SleepInDarknessGameTests::daylightTellsYouToWait, true),
            new TestCase("monsters_keep_you_awake_by_day", SleepInDarknessGameTests::monstersKeepYouAwakeByDay, false),
            new TestCase("getting_up_on_time", SleepInDarknessGameTests::gettingUpOnTime, false),
            new TestCase("restless_day_brings_phantoms", SleepInDarknessGameTests::restlessDayBringsPhantoms, false),
            new TestCase("sleeps_through_the_day", SleepInDarknessGameTests::sleepsThroughTheDay, false, true),
            new TestCase("dimension_tag_skips_the_check", SleepInDarknessGameTests::dimensionTagSkipsTheCheck, false),
            new TestCase("bed_tooltip_shows_the_light", SleepInDarknessGameTests::bedTooltipShowsTheLight, false),
            new TestCase("bed_tooltip_by_day_shows_the_night", SleepInDarknessGameTests::bedTooltipByDayShowsTheNight, true),
            new TestCase("bed_tooltip_blames_the_moon", SleepInDarknessGameTests::bedTooltipBlamesTheMoon, true),
            new TestCase("bed_tooltip_names_the_light_source", SleepInDarknessGameTests::bedTooltipNamesTheLightSource, false),
            new TestCase("message_shows_the_light_if_asked", SleepInDarknessGameTests::messageShowsTheLightIfAsked, false),
            new TestCase("message_names_the_light_source", SleepInDarknessGameTests::messageNamesTheLightSource, false),
            new TestCase("light_behind_a_lamp_is_not_named", SleepInDarknessGameTests::lightBehindALampIsNotNamed, false),
            new TestCase("light_source_sparkles", SleepInDarknessGameTests::lightSourceSparkles, false),
            new TestCase("message_counts_the_other_lights", SleepInDarknessGameTests::messageCountsTheOtherLights, false),
            new TestCase("stopped_time_never_gets_dark", SleepInDarknessGameTests::stoppedTimeNeverGetsDark, true),
            new TestCase("stopped_time_bed_tooltip", SleepInDarknessGameTests::stoppedTimeBedTooltip, true),
            new TestCase("message_names_the_sky", SleepInDarknessGameTests::messageNamesTheSky, true),
            new TestCase("no_bed_tooltip_where_beds_blow_up", SleepInDarknessGameTests::noBedTooltipWhereBedsBlowUp, false),
            new TestCase("rain_hides_the_moon_all_night", SleepInDarknessGameTests::rainHidesTheMoonAllNight, true),
            new TestCase("texts_match_the_translations", SleepInDarknessGameTests::textsMatchTheTranslations, false),
            new TestCase("config_is_synced_to_players", SleepInDarknessGameTests::configIsSyncedToPlayers, false));

    /** The translations the mod ships besides en_us. */
    public static final List<String> LANGUAGES = List.of("de_de", "es_es", "fr_fr", "it_it", "ja_jp", "ko_kr", "nl_nl",
            "pl_pl", "pt_br", "ru_ru", "tr_tr", "uk_ua", "zh_cn", "zh_tw");

    /** Midnight of the first night, which has a full moon. */
    private static final long MIDNIGHT = 18000;
    private static final long NOON = 6000;
    private static final long SUNSET = 12000;
    /** Late enough to go to bed, but the sky isn't as dark yet as it will be. */
    private static final long DUSK = 12600;
    private static final long MORNING = 24000 + 1000;
    private static final long DAY_LENGTH = 24000;

    private static final Stat<?> TIME_SINCE_REST = Stats.CUSTOM.get(Stats.TIME_SINCE_REST);

    /**
     * How long the test for lightWakesYouUp gives the light to wake a sleeper. The server doesn't tick mock players, so
     * the test does, but it has to be over several real ticks: some versions of Balm on Fabric run the players' tick
     * event with the level's tick instead.
     */
    private static final int SLEEP_TICKS = 3;

    /** How long it takes the server to skip the night: a player has to sleep for 100 ticks first. */
    private static final int NIGHT_TICKS = 110;

    // The room has stone walls from 0 to 4 on x and z, a floor at y 0 and a ceiling at y 3. The bed's head is next to a
    // spot for a light block, and the player stands in the opposite corner, within reach of the bed.
    private static final BlockPos BED_HEAD = new BlockPos(2, 1, 1);
    private static final BlockPos BED_FOOT = new BlockPos(2, 1, 2);
    private static final BlockPos LAMP = new BlockPos(3, 1, 1);
    private static final BlockPos BEHIND_LAMP = new BlockPos(4, 1, 1);
    private static final BlockPos PLAYER = new BlockPos(1, 1, 3);
    private static final BlockPos ABOVE_BED = BED_HEAD.above();
    private static final BlockPos CEILING = BED_HEAD.above(2);
    private static final BlockPos CORNER = new BlockPos(3, 1, 3);

    /** The room a test needs: whether it has a ceiling, and the level of the light block next to the bed (0 for none). */
    private record Room(boolean roof, int lamp) {
        static final Room DARK = new Room(true, 0);

        static Room lit(int lamp) {
            return new Room(true, lamp);
        }
    }

    /** The light rules from the config: the three limits, and whether a held light and the phase of the moon count. */
    private record Rules(int light, int blockLight, int skyLight, boolean heldLight, boolean moonPhases) {
        static final Rules DEFAULT = limits(7, 15, 15);

        static Rules limits(int light, int blockLight, int skyLight) {
            return new Rules(light, blockLight, skyLight, false, false);
        }

        static Rules of(SleepInDarknessConfig config) {
            return new Rules(config.maxLightLevel, config.maxBlockLightLevel, config.maxSkyLightLevel,
                    config.heldLightKeepsYouAwake, config.moonPhasesMatter);
        }

        Rules withHeldLight() {
            return new Rules(light, blockLight, skyLight, true, moonPhases);
        }

        Rules withMoonPhases() {
            return new Rules(light, blockLight, skyLight, heldLight, true);
        }

        void applyTo(SleepInDarknessConfig config) {
            config.maxLightLevel = light;
            config.maxBlockLightLevel = blockLight;
            config.maxSkyLightLevel = skyLight;
            config.heldLightKeepsYouAwake = heldLight;
            config.moonPhasesMatter = moonPhases;
        }
    }

    private record Attempt(boolean slept, boolean gotLightsOut, boolean gotBeautySleep, boolean gotUnderTheStars,
                           boolean setSpawn, Verdict verdict) {
    }

    /** A bed in a pitch-black room lets you sleep, and falling asleep there earns Lights Out. */
    public static void sleepsInTheDark(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    Attempt attempt = trySleep(helper, Rules.DEFAULT);
                    check(helper, attempt.slept(), "should fall asleep at light level 0");
                    check(helper, attempt.gotLightsOut(), "falling asleep at light level 0 should grant Lights Out");

                    skipTo(helper, MIDNIGHT + 4 * DAY_LENGTH);
                    try {
                        Attempt newMoon = trySleep(helper, Rules.DEFAULT);
                        check(helper, newMoon.slept() && !newMoon.gotUnderTheStars(),
                                "Under the Stars needs the open sky, not a ceiling at a new moon");
                    } finally {
                        skipTo(helper, MIDNIGHT);
                    }
                })
                .thenSucceed();
    }

    /** A light right next to the bed keeps you awake, and taking it away lets you sleep again. */
    public static void brightBedKeepsYouAwake(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(15), 14))
                .thenExecute(() -> {
                    Attempt attempt = trySleep(helper, Rules.DEFAULT);
                    check(helper, !attempt.slept(), "should stay awake at light level 14");
                    check(helper, attempt.verdict() == Verdict.TOO_BRIGHT, "should be too bright, not " + attempt.verdict());
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> check(helper, trySleep(helper, Rules.DEFAULT).slept(),
                        "should fall asleep once the light is gone"))
                .thenSucceed();
    }

    /** Trying to sleep in a bright bed still makes it your respawn point, like any other bed. */
    public static void brightBedSetsYourSpawn(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(15), 14))
                .thenExecute(() -> {
                    Attempt attempt = trySleep(helper, Rules.DEFAULT);
                    check(helper, !attempt.slept(), "should stay awake at light level 14");
                    check(helper, attempt.setSpawn(), "a bright bed should still become the respawn point");
                })
                .thenSucceed();
    }

    /** maxLightLevel itself is still dark enough, one more is not, and Lights Out needs complete darkness. */
    public static void lightLimitIsInclusive(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(8), 7))
                .thenExecute(() -> {
                    Attempt attempt = trySleep(helper, Rules.DEFAULT);
                    check(helper, attempt.slept(), "should fall asleep at light level 7 with maxLightLevel 7");
                    check(helper, !attempt.gotLightsOut(), "Lights Out should need light level 0, not 7");
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(9), 8))
                .thenExecute(() -> check(helper, !trySleep(helper, Rules.DEFAULT).slept(),
                        "should stay awake at light level 8 with maxLightLevel 7"))
                .thenSucceed();
    }

    /** maxBlockLightLevel limits block light on its own, even with maxLightLevel turned off. */
    public static void blockLightLimit(GameTestHelper helper) {
        Rules rules = Rules.limits(15, 3, 15);
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> {
                    Attempt attempt = trySleep(helper, rules);
                    check(helper, !attempt.slept(), "should stay awake at block light 4 with maxBlockLightLevel 3");
                    check(helper, attempt.verdict() == Verdict.TOO_MUCH_BLOCK_LIGHT,
                            "should be too much block light, not " + attempt.verdict());
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(4), 3))
                .thenExecute(() -> check(helper, trySleep(helper, rules).slept(),
                        "should fall asleep at block light 3 with maxBlockLightLevel 3"))
                .thenSucceed();
    }

    /** maxSkyLightLevel limits the moonlight that reaches a bed under the open sky. */
    public static void skyLightLimit(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    // The light level at the bed is the brighter of block light and moonlight, so it's the moonlight.
                    int moonlight = light(helper);
                    Attempt attempt = trySleep(helper, Rules.limits(15, 15, moonlight - 1));
                    check(helper, !attempt.slept(),
                            "should stay awake in moonlight " + moonlight + " with maxSkyLightLevel " + (moonlight - 1));
                    check(helper, attempt.verdict() == Verdict.TOO_MUCH_SKY_LIGHT,
                            "should be too much sky light, not " + attempt.verdict());
                    check(helper, trySleep(helper, Rules.limits(15, 15, moonlight)).slept(),
                            "should fall asleep in moonlight " + moonlight + " with maxSkyLightLevel " + moonlight);
                })
                .thenSucceed();
    }

    /** Limits below 0 count as 0 instead of making every bed too bright. */
    public static void outOfRangeLimitsAreClamped(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> check(helper, trySleep(helper, Rules.limits(-5, -5, -5)).slept(),
                        "negative limits should count as 0, so light level 0 is still dark enough"))
                .thenSucceed();
    }

    /** A dark bed doesn't overrule another mod that refuses the sleep attempt. */
    public static void otherModsCanStillRefuse(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    otherModRefuses = true;
                    boolean slept;
                    try {
                        slept = trySleep(helper, Rules.DEFAULT).slept();
                    } finally {
                        otherModRefuses = false;
                    }
                    check(helper, !slept, "another mod's refusal should keep the player awake in a dark bed");
                    check(helper, trySleep(helper, Rules.DEFAULT).slept(),
                            "should fall asleep once the other mod stops refusing");
                })
                .thenSucceed();
    }

    /** With heldLightKeepsYouAwake on, a light in either hand counts as if it were at the bed. */
    public static void heldLightKeepsYouAwake(GameTestHelper helper) {
        Rules heldLight = Rules.DEFAULT.withHeldLight();
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    check(helper, trySleep(helper, Rules.DEFAULT, holding(Items.TORCH, Items.AIR)).slept(),
                            "a held torch shouldn't count while heldLightKeepsYouAwake is off");

                    Attempt torch = trySleep(helper, heldLight, holding(Items.TORCH, Items.AIR));
                    check(helper, !torch.slept(), "a torch in hand should keep you awake");
                    check(helper, torch.verdict() == Verdict.HOLDING_LIGHT,
                            "the torch should be what keeps you awake, not " + torch.verdict());

                    check(helper, !trySleep(helper, heldLight, holding(Items.STONE, Items.LANTERN)).slept(),
                            "a lantern in the off hand should keep you awake");
                    Attempt lava = trySleep(helper, heldLight, holding(Items.LAVA_BUCKET, Items.AIR));
                    check(helper, !lava.slept() && lava.verdict() == Verdict.HOLDING_LIGHT,
                            "a lava bucket in hand should keep you awake, but it's " + lava.verdict());
                    check(helper, trySleep(helper, heldLight, holding(Items.WATER_BUCKET, Items.BUCKET)).slept(),
                            "other buckets shouldn't keep you awake");
                    check(helper, trySleep(helper, heldLight, holding(Items.STONE, Items.AIR)).slept(),
                            "a block that gives off no light shouldn't keep you awake");
                    check(helper, trySleep(helper, heldLight, holding(Items.REDSTONE_TORCH, Items.AIR)).slept(),
                            "a redstone torch, light level 7, should be dark enough with maxLightLevel 7");
                })
                .thenSucceed();
    }

    /** Someone wearing an item from the sleep_masks tag sleeps in any light, and earns Beauty Sleep for it. */
    public static void sleepMaskLetsYouSleep(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(15), 14))
                .thenExecute(() -> {
                    Attempt mask = trySleep(helper, Rules.DEFAULT, wearing(Items.CARVED_PUMPKIN));
                    check(helper, mask.slept(), "should fall asleep at light level 14 with a carved pumpkin on");
                    check(helper, mask.verdict() == Verdict.WEARING_SLEEP_MASK,
                            "the sleep mask should be what lets you sleep, not " + mask.verdict());
                    check(helper, mask.gotBeautySleep(), "sleeping at light level 14 with a sleep mask should grant Beauty Sleep");

                    check(helper, trySleep(helper, Rules.DEFAULT.withHeldLight(), wearing(Items.CARVED_PUMPKIN)
                            .andThen(holding(Items.TORCH, Items.AIR))).slept(), "a sleep mask should also keep out a held light");
                    check(helper, !trySleep(helper, Rules.DEFAULT, wearing(Items.IRON_HELMET)).slept(),
                            "a helmet isn't a sleep mask, so it should be too bright");
                    check(helper, !trySleep(helper, Rules.DEFAULT, holding(Items.CARVED_PUMPKIN, Items.AIR)).slept(),
                            "a carved pumpkin in hand isn't on your head, so it should be too bright");
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    Attempt mask = trySleep(helper, Rules.DEFAULT, wearing(Items.CARVED_PUMPKIN));
                    check(helper, mask.slept(), "should fall asleep in the dark with a sleep mask on");
                    check(helper, !mask.gotBeautySleep(), "Beauty Sleep should need bright light");
                })
                .thenSucceed();
    }

    /** With lightWakesYouUp on, a light that goes on next to the bed wakes the sleeper, unless they wear a sleep mask. */
    public static void lightWakesYouUp(GameTestHelper helper) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        AtomicReference<ServerPlayer> sleeper = new AtomicReference<>();
        Runnable tick = () -> sleeper.get().doTick();
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    sleeper.set(putToSleep(helper));
                    config.lightWakesYouUp = true;
                })
                .thenExecuteFor(SLEEP_TICKS, tick)
                .thenExecute(() -> {
                    check(helper, sleeper.get().isSleeping(), "should stay asleep in the dark");
                    config.lightWakesYouUp = false;
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(15), 14))
                .thenExecuteFor(SLEEP_TICKS, tick)
                .thenExecute(() -> {
                    check(helper, sleeper.get().isSleeping(), "light shouldn't wake you while lightWakesYouUp is off");
                    sleeper.get().setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
                    config.lightWakesYouUp = true;
                })
                .thenExecuteFor(SLEEP_TICKS, tick)
                .thenExecute(() -> {
                    check(helper, sleeper.get().isSleeping(), "light shouldn't wake you with a sleep mask on");
                    check(helper, !hasAdvancement(helper, sleeper.get(), "rude_awakening"),
                            "Rude Awakening should need a light that wakes you up");
                    sleeper.get().setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                })
                .thenExecuteFor(SLEEP_TICKS, tick)
                .thenExecute(() -> {
                    config.lightWakesYouUp = false;
                    check(helper, !sleeper.get().isSleeping(), "light level 14 should wake you with lightWakesYouUp on");
                    check(helper, hasAdvancement(helper, sleeper.get(), "rude_awakening"),
                            "being woken up by a light should grant Rude Awakening");
                    helper.getLevel().getServer().getPlayerList().remove(sleeper.get());
                })
                .thenSucceed();
    }

    /** Only block light wakes a sleeper: the sky getting too bright for the limits, like at sunrise, doesn't. */
    public static void moonlightDoesNotWakeYou(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    SleepInDarknessConfig config = new SleepInDarknessConfig();
                    config.maxLightLevel = light(helper) - 1;
                    BlockPos bed = helper.absolutePos(BED_HEAD);
                    LightCheck.Result awake = LightCheck.check(helper.getLevel(), bed, LightCheck.Sleeper.EMPTY_HANDED, config,
                            helper.getLevel().getSkyDarken());
                    check(helper, awake.verdict() == Verdict.TOO_BRIGHT,
                            "the moonlight should be too bright to fall asleep in, not " + awake.verdict());
                    LightCheck.Result asleep = LightCheck.checkAsleep(helper.getLevel(), bed, false, config);
                    check(helper, asleep.canSleep(), "the moonlight shouldn't wake a sleeper, but it's " + asleep.verdict());
                })
                .thenSucceed();
    }

    /** With moonPhasesMatter on, a full moon is too bright to sleep under, and a new moon gives no light at all. */
    public static void moonPhasesChangeTheNight(GameTestHelper helper) {
        int night = LightCheck.NIGHT_SKY_DARKEN;
        checkMoon(helper, "a full moon", 5, night, 0, false);
        checkMoon(helper, "a waning gibbous moon", 7, night, 1, false);
        checkMoon(helper, "a half moon", 10, night, 2, false);
        checkMoon(helper, "a crescent moon", 12, night, 5, false);
        checkMoon(helper, "a new moon", 15, night, 4, false);
        checkMoon(helper, "a full moon behind rain clouds", night, night, 0, true);
        checkMoon(helper, "a new moon behind rain clouds", 15, night, 4, true);
        checkMoon(helper, "a full moon in daylight", 0, 0, 0, false);
        checkMoon(helper, "a full moon at dusk", 5, 8, 0, false);
        checkMoon(helper, "a new moon at dusk", 8, 8, 4, false);
        checkMoonlight(helper, 15, 0, 15);
        checkMoonlight(helper, 15, 2, 8);
        checkMoonlight(helper, 15, 4, 0);
        checkMoonlight(helper, 5, 0, 5);
        checkMoonlight(helper, 5, 1, 4);
        checkMoonlight(helper, 0, 0, 0);
        checkMoonlight(helper, 20, 0, 15);
        checkMoonlight(helper, -1, 0, 0);

        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    Attempt usualNight = trySleep(helper, Rules.DEFAULT);
                    check(helper, usualNight.slept(), "should fall asleep under a full moon while moonPhasesMatter is off");
                    check(helper, !usualNight.gotUnderTheStars(), "Under the Stars needs a new moon, not a full one");
                    Attempt fullMoon = trySleep(helper, Rules.DEFAULT.withMoonPhases());
                    check(helper, !fullMoon.slept(), "a full moon should keep you awake");
                    check(helper, fullMoon.verdict() == Verdict.TOO_BRIGHT, "should be too bright, not " + fullMoon.verdict());
                    check(helper, trySleep(helper, Rules.limits(10, 15, 15).withMoonPhases()).slept(),
                            "should fall asleep under a full moon, light level 10, with maxLightLevel 10");
                    check(helper, withSettings(config -> config.fullMoonLightLevel = 7,
                                    () -> trySleep(helper, Rules.DEFAULT.withMoonPhases())).slept(),
                            "should fall asleep under a full moon with fullMoonLightLevel 7");

                    // Four nights later, and back within the same tick, because every running test shares the time. The
                    // sky light has its own limit here, so that light from outside the room doesn't count.
                    skipTo(helper, MIDNIGHT + 4 * DAY_LENGTH);
                    try {
                        check(helper, !trySleep(helper, Rules.limits(15, 15, 0)).slept(),
                                "a new moon shouldn't make the night darker while moonPhasesMatter is off");
                        check(helper, trySleep(helper, Rules.limits(15, 15, 0).withMoonPhases()).slept(),
                                "should fall asleep under a new moon with maxSkyLightLevel 0");
                        Attempt newMoon = trySleep(helper, Rules.DEFAULT);
                        check(helper, newMoon.slept() && newMoon.gotUnderTheStars(),
                                "sleeping under the open sky at a new moon should give Under the Stars, with the default config too");
                    } finally {
                        skipTo(helper, MIDNIGHT);
                    }
                })
                .thenSucceed();
    }

    /** Changes the time with immediate effect: the game remembers the phase of the moon for the rest of the tick. */
    private static void skipTo(GameTestHelper helper, long time) {
        helper.setTime(time);
        helper.getLevel().environmentAttributes().invalidateTickCache();
    }

    private static void checkMoon(GameTestHelper helper, String moon, int expected, int skyDarken, int phase, boolean raining) {
        int actual = LightCheck.withMoon(skyDarken, phase, raining, new SleepInDarknessConfig());
        check(helper, actual == expected, moon + " should dim the sky light by " + expected + ", not " + actual);
    }

    /** Checks the light level that the moon gives an open sky on a clear night, with this fullMoonLightLevel. */
    private static void checkMoonlight(GameTestHelper helper, int fullMoonLightLevel, int phase, int expected) {
        SleepInDarknessConfig config = new SleepInDarknessConfig();
        config.fullMoonLightLevel = fullMoonLightLevel;
        int actual = LightCheck.MAX_LIGHT - LightCheck.withMoon(LightCheck.NIGHT_SKY_DARKEN, phase, false, config);
        check(helper, actual == expected, "with fullMoonLightLevel " + fullMoonLightLevel + ", moon phase " + phase
                + " should give light level " + expected + ", not " + actual);
    }

    /** With wellRested on, sleeping through the night at light level 0 gives you Regeneration, and anything less doesn't. */
    public static void darkNightLeavesYouWellRested(GameTestHelper helper) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        AtomicReference<ServerPlayer> sleeper = new AtomicReference<>();
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    check(helper, wakesUpRested(helper, true, DAY_LENGTH), "should wake up rested when the night is skipped");
                    check(helper, wakesUpRested(helper, true, 23461), "should wake up rested at sunrise");
                    check(helper, !wakesUpRested(helper, true, MIDNIGHT + 200), "getting up at night shouldn't leave you rested");
                    check(helper, !wakesUpRested(helper, false, DAY_LENGTH), "shouldn't be rested while wellRested is off");
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(2), 1))
                .thenExecute(() -> check(helper, !wakesUpRested(helper, true, DAY_LENGTH),
                        "light level 1 isn't complete darkness, so it shouldn't leave you rested"))
                // Now sleep until the server skips the night. The other tests are long done by then.
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    sleeper.set(putToSleep(helper));
                    config.wellRested = true;
                })
                .thenExecuteFor(NIGHT_TICKS, () -> sleeper.get().doTick())
                .thenExecute(() -> {
                    config.wellRested = false;
                    helper.setTime(MIDNIGHT);
                    check(helper, !sleeper.get().isSleeping(), "should wake up once the server skips the night");
                    check(helper, sleeper.get().hasEffect(MobEffects.REGENERATION), "should be rested in the morning");
                    helper.getLevel().getServer().getPlayerList().remove(sleeper.get());
                })
                .thenSucceed();
    }

    /**
     * With restlessNights on, sleeping through the night at light level 4 or higher slows you down in the morning. A
     * darker bed or a sleep mask lets you sleep well.
     */
    public static void restlessNightSlowsYouDown(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> {
                    check(helper, wakesUpSlow(helper, true, Items.AIR, DAY_LENGTH), "light level 4 should make the night restless");
                    check(helper, !wakesUpSlow(helper, true, Items.AIR, MIDNIGHT + 200), "getting up at night shouldn't slow you down");
                    check(helper, !wakesUpSlow(helper, true, Items.CARVED_PUMPKIN, DAY_LENGTH), "a sleep mask should keep the light out");
                    check(helper, !wakesUpSlow(helper, false, Items.AIR, DAY_LENGTH), "shouldn't be slow while restlessNights is off");
                    check(helper, !wakesUpRested(helper, true, DAY_LENGTH), "a restless night shouldn't leave you rested");
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(4), 3))
                .thenExecute(() -> check(helper, !wakesUpSlow(helper, true, Items.AIR, DAY_LENGTH),
                        "light level 3 is dark enough to sleep well"))
                .thenSucceed();
    }
    /** Whether a player who sleeps until wakeTime, with or without a helmet on, wakes up with Slowness. */
    private static boolean wakesUpSlow(GameTestHelper helper, boolean restlessNights, Item helmet, long wakeTime) {
        return effectsInTheMorning(helper, config -> config.restlessNights = restlessNights, helmet, wakeTime)
                .containsKey(MobEffects.SLOWNESS);
    }

    /** Whether a player who sleeps until wakeTime wakes up with Regeneration. */
    private static boolean wakesUpRested(GameTestHelper helper, boolean wellRested, long wakeTime) {
        return effectsInTheMorning(helper, config -> config.wellRested = wellRested, Items.AIR, wakeTime)
                .containsKey(MobEffects.REGENERATION);
    }

    /** The effects on a player who sleeps until wakeTime with these settings, and how many ticks they last. */
    private static Map<Holder<MobEffect>, Integer> effectsInTheMorning(GameTestHelper helper, Consumer<SleepInDarknessConfig> settings,
                                                                  Item helmet, long wakeTime) {
        return withSettings(settings, () -> {
            ServerPlayer player = putToSleep(helper);
            try {
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
                SleepQuality.tick(player, MIDNIGHT);
                check(helper, player.getActiveEffects().isEmpty(), "the night shouldn't have an effect while still asleep");
                player.stopSleepInBed(true, true);
                SleepQuality.tick(player, wakeTime);
                return player.getActiveEffectsMap().entrySet().stream()
                        .collect(Collectors.toMap(Map.Entry::getKey, effect -> effect.getValue().getDuration()));
            } finally {
                helper.getLevel().getServer().getPlayerList().remove(player);
            }
        });
    }

    /** The settings for how dark or bright a night has to be for wellRested and restlessNights, and for how long they last. */
    public static void sleepQualitySettings(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> {
                    checkMorning(helper, config -> {
                        config.restlessNights = true;
                        config.restlessNightsSeconds = 10;
                    }, Items.AIR, Map.of(MobEffects.SLOWNESS, 200));
                    checkMorning(helper, config -> {
                        config.restlessNights = true;
                        config.restlessNightsLightLevel = 5;
                    }, Items.AIR, Map.of());
                    checkMorning(helper, config -> {
                        config.restlessNights = true;
                        config.restlessNightsSeconds = 0;
                    }, Items.AIR, Map.of());
                    // Even if every night is restless, a sleep mask keeps the light out.
                    checkMorning(helper, config -> {
                        config.restlessNights = true;
                        config.restlessNightsLightLevel = 0;
                    }, Items.CARVED_PUMPKIN, Map.of());

                    checkMorning(helper, config -> {
                        config.wellRested = true;
                        config.wellRestedLightLevel = 4;
                        config.wellRestedSeconds = 5;
                    }, Items.AIR, Map.of(MobEffects.REGENERATION, 100));
                    checkMorning(helper, config -> {
                        config.wellRested = true;
                        config.wellRestedLightLevel = 3;
                    }, Items.AIR, Map.of());
                    // A night can't be both.
                    checkMorning(helper, config -> {
                        config.wellRested = true;
                        config.wellRestedLightLevel = 4;
                        config.restlessNights = true;
                    }, Items.AIR, Map.of(MobEffects.SLOWNESS, 600));
                    checkMorning(helper, config -> {
                        config.wellRested = true;
                        config.wellRestedLightLevel = 4;
                        config.phantomsAfterRestlessNights = true;
                    }, Items.AIR, Map.of());
                })
                .thenSucceed();
    }

    /** Checks which effects a player has after a whole night with these settings, and how many ticks they last. */
    private static void checkMorning(GameTestHelper helper, Consumer<SleepInDarknessConfig> settings, Item helmet,
                                     Map<Holder<MobEffect>, Integer> expected) {
        Map<Holder<MobEffect>, Integer> effects = effectsInTheMorning(helper, settings, helmet, DAY_LENGTH);
        check(helper, effects.equals(expected), "should wake up with " + expected + ", not " + effects);
    }

    /**
     * With phantomsAfterRestlessNights on, a night in a bed that's only just dark enough counts toward the three days
     * without rest after which the game sends phantoms.
     */
    public static void restlessNightBringsPhantoms(GameTestHelper helper) {
        int twoDays = (int) (2 * DAY_LENGTH);
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> {
                    int restOfTheNight = (int) (DAY_LENGTH - MIDNIGHT);
                    checkTimeSinceRest(helper, true, Items.AIR, DAY_LENGTH, twoDays, twoDays + restOfTheNight);
                    checkTimeSinceRest(helper, true, Items.AIR, MIDNIGHT + 200, twoDays, twoDays + 200);
                    checkTimeSinceRest(helper, true, Items.AIR, MIDNIGHT + 5 * DAY_LENGTH, twoDays, twoDays + (int) DAY_LENGTH);
                    checkTimeSinceRest(helper, true, Items.AIR, 0, twoDays, twoDays);
                    checkTimeSinceRest(helper, true, Items.CARVED_PUMPKIN, DAY_LENGTH, 0, 0);
                    checkTimeSinceRest(helper, false, Items.AIR, DAY_LENGTH, 0, 0);
                    diesInBed(helper, twoDays);
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(4), 3))
                .thenExecute(() -> checkTimeSinceRest(helper, true, Items.AIR, DAY_LENGTH, 0, 0))
                .thenSucceed();
    }

    /**
     * Puts a player to bed who hasn't rested for two days, and checks how long the game says they haven't rested, both
     * while they're asleep and once they get up at wakeTime.
     */
    private static void checkTimeSinceRest(GameTestHelper helper, boolean phantoms, Item helmet, long wakeTime,
                                           int expectedAsleep, int expectedAwake) {
        withSettings(config -> config.phantomsAfterRestlessNights = phantoms, () -> {
            ServerPlayer player = putTiredPlayerToSleep(helper, helmet);
            try {
                SleepQuality.tick(player, MIDNIGHT);
                int asleep = timeSinceRest(player);
                player.stopSleepInBed(true, true);
                SleepQuality.tick(player, wakeTime);
                int awake = timeSinceRest(player);
                check(helper, asleep == expectedAsleep && awake == expectedAwake, "the time since the last rest should be "
                        + expectedAsleep + " in bed and " + expectedAwake + " after getting up at " + wakeTime + ", not "
                        + asleep + " and " + awake + ", with phantomsAfterRestlessNights " + phantoms + " and " + helmet);
                return null;
            } finally {
                helper.getLevel().getServer().getPlayerList().remove(player);
            }
        });
    }

    /** Dying resets the time since the last rest, and a restless night before it shouldn't bring that back. */
    private static void diesInBed(GameTestHelper helper, int timeAwake) {
        withSettings(config -> config.phantomsAfterRestlessNights = true, () -> {
            ServerPlayer player = putTiredPlayerToSleep(helper, Items.AIR);
            try {
                SleepQuality.tick(player, MIDNIGHT);
                check(helper, timeSinceRest(player) == timeAwake, "a restless night shouldn't count as rest");
                player.stopSleepInBed(true, true);
                player.setHealth(0);
                player.getStats().setValue(player, TIME_SINCE_REST, 0);
                SleepQuality.tick(player, DAY_LENGTH);
                check(helper, timeSinceRest(player) == 0, "dying in bed should reset the time since the last rest");
                return null;
            } finally {
                helper.getLevel().getServer().getPlayerList().remove(player);
            }
        });
    }

    /** Puts a player to bed who hasn't rested for two days. */
    private static ServerPlayer putTiredPlayerToSleep(GameTestHelper helper, Item helmet) {
        ServerPlayer player = putToSleep(helper, awake -> {
            awake.getStats().setValue(awake, TIME_SINCE_REST, (int) (2 * DAY_LENGTH));
            SleepQuality.tick(awake, MIDNIGHT);
        });
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
        return player;
    }

    private static int timeSinceRest(ServerPlayer player) {
        return player.getStats().getValue(TIME_SINCE_REST);
    }

    /** With sleepThroughTheDay on, you can go to bed by day too, if the bed is dark enough for the night. */
    public static void darkRoomLetsYouSleepByDay(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(8), 7))
                .thenExecute(() -> at(helper, NOON, () -> {
                    check(helper, trySleep(helper, Rules.DEFAULT).slept(), "should fall asleep by day at light level 7");
                    check(helper, !trySleepByNightOnly(helper, Items.AIR).slept(),
                            "should stay awake by day while sleepThroughTheDay is off");

                    otherModRefuses = true;
                    try {
                        check(helper, !trySleep(helper, Rules.DEFAULT).slept(), "another mod should still be able to refuse by day");
                    } finally {
                        otherModRefuses = false;
                    }
                }))
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(9), 8))
                .thenExecute(() -> at(helper, NOON, () -> {
                    Attempt attempt = trySleep(helper, Rules.DEFAULT);
                    check(helper, !attempt.slept() && attempt.verdict() == Verdict.TOO_BRIGHT,
                            "light level 8 should be too bright by day, but it's " + attempt.verdict());
                    check(helper, attempt.setSpawn(), "a bright bed should still become the respawn point by day");
                }))
                .thenSucceed();
    }

    /** The sun itself is too bright to sleep in, unless you wear a sleep mask. */
    public static void daylightKeepsYouAwake(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> at(helper, NOON, () -> {
                    Attempt attempt = trySleep(helper, Rules.DEFAULT);
                    check(helper, !attempt.slept() && attempt.verdict() == Verdict.TOO_BRIGHT,
                            "broad daylight should be too bright, but it's " + attempt.verdict());
                    check(helper, trySleep(helper, Rules.DEFAULT, wearing(Items.CARVED_PUMPKIN)).slept(),
                            "a sleep mask should keep the daylight out");
                    check(helper, !trySleepByNightOnly(helper, Items.CARVED_PUMPKIN).slept(),
                            "a sleep mask shouldn't help by day while sleepThroughTheDay is off");
                }))
                .thenExecute(() -> at(helper, 4 * DAY_LENGTH + NOON, () -> {
                    Attempt attempt = trySleep(helper, Rules.DEFAULT, wearing(Items.CARVED_PUMPKIN));
                    check(helper, attempt.slept() && !attempt.gotUnderTheStars(),
                            "there are no stars at noon, even if the night will have a new moon");
                }))
                .thenSucceed();
    }

    /** The message for a bed that will be dark enough once the sun is down says so. Other beds get the usual message. */
    public static void daylightTellsYouToWait(GameTestHelper helper) {
        String wait = "It's too bright to fall asleep here until it gets dark";
        String tooBright = "It's too bright to fall asleep here";
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    int nightLight = light(helper);
                    at(helper, NOON, () -> {
                        checkMessage(helper, "at noon", wait, config -> {
                        });
                        checkMessage(helper, "at noon", wait + " (15/7)", config -> config.showLightLevelInMessage = true);
                        checkMessage(helper, "at noon, too bright at night as well", tooBright + ". Light source: Sky",
                                config -> config.maxLightLevel = nightLight - 1);
                        checkMessage(helper, "at noon before a full moon", tooBright + ". Light source: Sky",
                                config -> config.moonPhasesMatter = true);
                    });
                    at(helper, DUSK, () -> checkMessage(helper, "at dusk", wait, config -> {
                    }));
                    checkMessage(helper, "at night", tooBright + ". Light source: Sky",
                            config -> config.maxLightLevel = nightLight - 1);
                    checkMessage(helper, "under a full moon", tooBright + ". Light source: Full moon",
                            config -> config.moonPhasesMatter = true);
                })
                // The lamp keeps this bed too bright, whatever the sun does.
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(15), 14))
                .thenExecute(() -> at(helper, NOON, () -> checkMessage(helper, "next to a lamp", tooBright, config -> {
                })))
                .thenSucceed();
    }

    /** Has a player try to sleep with the default settings, changed by {@code settings}, and checks what the game tells them. */
    private static void checkMessage(GameTestHelper helper, String when, String expected, Consumer<SleepInDarknessConfig> settings) {
        SurvivalPlayer player = joinInSurvival(helper);
        try {
            withSettings(config -> {
                copySettings(new SleepInDarknessConfig(), config);
                settings.accept(config);
            }, () -> {
                player.messages.clear();
                helper.useBlock(BED_HEAD, player);
                return null;
            });
            check(helper, !player.isSleeping() && player.messages.equals(List.of(expected)),
                    when + " it should say \"" + expected + "\", not " + player.messages);
        } finally {
            leave(helper, player);
        }
    }

    /** Monsters nearby keep you awake by day, the same as at night. */
    public static void monstersKeepYouAwakeByDay(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> at(helper, NOON, () -> {
                    SurvivalPlayer player = joinInSurvival(helper);
                    Monster zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, PLAYER);
                    try {
                        helper.useBlock(BED_HEAD, player);
                        check(helper, !player.isSleeping(), "a zombie next to the bed should keep you awake by day");
                        zombie.discard();
                        helper.useBlock(BED_HEAD, player);
                        check(helper, player.isSleeping(), "should fall asleep by day once the zombie is gone");
                    } finally {
                        zombie.discard();
                        leave(helper, player);
                    }
                }))
                .thenSucceed();
    }

    /** Whoever went to bed at night gets up at dawn, as always, and whoever did by day gets up at nightfall. */
    public static void gettingUpOnTime(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    ServerPlayer nightSleeper = putToSleep(helper);
                    try {
                        checkAsleep(helper, nightSleeper, MIDNIGHT, true, "after going to bed at night");
                        checkAsleep(helper, nightSleeper, MORNING, false, "after a whole night");
                        check(helper, !hasAdvancement(helper, nightSleeper, "night_shift"), "a night isn't a Night Shift");
                    } finally {
                        leave(helper, nightSleeper);
                    }

                    ServerPlayer daySleeper = putToSleepAt(helper, NOON);
                    try {
                        at(helper, NOON, () -> check(helper, DaySleep.skipsTheDay(helper.getLevel()),
                                "going to bed at noon should be for the day"));
                        checkAsleep(helper, daySleeper, NOON, true, "after going to bed by day");
                        checkAsleep(helper, daySleeper, DaySleep.NIGHTFALL - 1, true, "until nightfall");
                        check(helper, !hasAdvancement(helper, daySleeper, "night_shift"), "Night Shift should wait for nightfall");
                        checkAsleep(helper, daySleeper, DaySleep.NIGHTFALL, false, "even if the server doesn't skip the day");
                        check(helper, hasAdvancement(helper, daySleeper, "night_shift"), "should get Night Shift at nightfall");
                    } finally {
                        leave(helper, daySleeper);
                    }

                    ServerPlayer sunsetSleeper = putToSleepAt(helper, SUNSET);
                    try {
                        at(helper, SUNSET, () -> check(helper, !DaySleep.skipsTheDay(helper.getLevel()),
                                "going to bed at sunset should be for the night"));
                        checkAsleep(helper, sunsetSleeper, SUNSET, true, "after going to bed at sunset");
                        checkAsleep(helper, sunsetSleeper, DaySleep.NIGHTFALL, true, "after going to bed at sunset");
                        checkAsleep(helper, sunsetSleeper, MIDNIGHT, true, "after going to bed at sunset");
                        check(helper, !hasAdvancement(helper, sunsetSleeper, "night_shift"), "Night Shift should take a day in bed");
                        checkAsleep(helper, sunsetSleeper, MORNING, false, "after going to bed at sunset");
                    } finally {
                        leave(helper, sunsetSleeper);
                    }

                    ServerPlayer earlyBird = putToSleepAt(helper, NOON);
                    try {
                        earlyBird.stopSleepInBed(true, true);
                        checkAsleep(helper, earlyBird, NOON + 200, false, "after getting up");
                        checkAsleep(helper, earlyBird, DaySleep.NIGHTFALL, false, "after getting up");
                        check(helper, !hasAdvancement(helper, earlyBird, "night_shift"), "getting up early isn't a Night Shift");
                    } finally {
                        leave(helper, earlyBird);
                    }

                    ServerPlayer bedless = putToSleepAt(helper, NOON);
                    try {
                        helper.setBlock(BED_HEAD, Blocks.AIR);
                        checkAsleep(helper, bedless, NOON, false, "without a bed");
                    } finally {
                        leave(helper, bedless);
                    }
                })
                .thenSucceed();
    }

    /** With phantomsAfterRestlessNights on, a day in a bed that's only just dark enough doesn't count as rest either. */
    public static void restlessDayBringsPhantoms(GameTestHelper helper) {
        int twoDays = (int) (2 * DAY_LENGTH);
        int afternoon = 5000;
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> withSettings(config -> config.phantomsAfterRestlessNights = true, () -> {
                    ServerPlayer player = putTiredPlayerToSleepByDay(helper);
                    try {
                        at(helper, NOON, () -> tick(player));
                        check(helper, timeSinceRest(player) == twoDays, "a restless day shouldn't count as rest");
                        at(helper, NOON + afternoon, () -> tick(player));
                        check(helper, timeSinceRest(player) == twoDays + afternoon,
                                "a restless day should count as staying up, but it's " + timeSinceRest(player));

                        // Once it's dark it's a night of its own.
                        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
                        at(helper, DaySleep.NIGHTFALL - 100, () -> tick(player));
                        check(helper, timeSinceRest(player) == 0, "a good night after a restless day should count as rest");
                    } finally {
                        leave(helper, player);
                    }

                    ServerPlayer wokenAtNightfall = putTiredPlayerToSleepByDay(helper);
                    try {
                        at(helper, NOON, () -> tick(wokenAtNightfall));
                        wokenAtNightfall.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
                        at(helper, DaySleep.NIGHTFALL, () -> tick(wokenAtNightfall));
                        check(helper, !wokenAtNightfall.isSleeping(), "should wake up at nightfall");
                        check(helper, timeSinceRest(wokenAtNightfall) >= twoDays + DaySleep.NIGHTFALL - NOON,
                                "waking up at nightfall shouldn't make up for a restless day, but it's "
                                        + timeSinceRest(wokenAtNightfall));
                    } finally {
                        leave(helper, wokenAtNightfall);
                    }
                    return null;
                }))
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(4), 3))
                .thenExecute(() -> withSettings(config -> config.phantomsAfterRestlessNights = true, () -> {
                    ServerPlayer player = putTiredPlayerToSleepByDay(helper);
                    try {
                        at(helper, NOON, () -> tick(player));
                        check(helper, timeSinceRest(player) == 0, "a day in a dark bed should count as rest");
                    } finally {
                        leave(helper, player);
                    }
                    return null;
                }))
                .thenSucceed();
    }

    /** Once everyone on the server is asleep by day, it skips to nightfall, not to the next morning. */
    public static void sleepsThroughTheDay(GameTestHelper helper) {
        AtomicReference<SurvivalPlayer> sleeper = new AtomicReference<>();
        helper.setTime(NOON);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    build(helper, Room.DARK);
                    check(helper, helper.getLevel().isBrightOutside(), "waiting for the day");
                    check(helper, light(helper) == 0, "waiting for the light to settle, it's block light "
                            + blockLight(helper) + " and sky light " + skyLight(helper));
                })
                .thenExecute(() -> {
                    SurvivalPlayer player = joinInSurvival(helper);
                    sleeper.set(player);
                    helper.useBlock(BED_HEAD, player);
                    check(helper, player.isSleeping(), "should fall asleep by day, but it says " + player.messages);
                    check(helper, player.messages.contains("Sleeping through this day"),
                            "it should say everyone sleeps through the day, not " + player.messages);
                })
                .thenExecuteFor(NIGHT_TICKS, () -> sleeper.get().doTick())
                .thenExecute(() -> {
                    ServerPlayer player = sleeper.get();
                    long time = time(helper);
                    boolean asleep = player.isSleeping();
                    boolean nightShift = hasAdvancement(helper, player, "night_shift");
                    leave(helper, player);
                    check(helper, !asleep, "should wake up once the server skips the day");
                    check(helper, time >= DaySleep.NIGHTFALL && time < DaySleep.NIGHTFALL + NIGHT_TICKS,
                            "should wake up at nightfall, not at " + time);
                    check(helper, nightShift, "sleeping through the day should grant Night Shift");
                })
                // Leaves the night to the other tests, in case they come next.
                .thenExecute(() -> helper.setTime(MIDNIGHT))
                .thenWaitUntil(() -> waitForNight(helper))
                .thenSucceed();
    }

    /** Runs something at another time of day, and sets the clock back right after, since every running test shares it. */
    private static void at(GameTestHelper helper, long time, Runnable action) {
        long now = time(helper);
        try {
            skipTo(helper, time);
            helper.getLevel().updateSkyBrightness();
            action.run();
        } finally {
            skipTo(helper, now);
            helper.getLevel().updateSkyBrightness();
        }
    }

    private static long time(GameTestHelper helper) {
        return helper.getLevel().getDefaultClockTime();
    }

    /** The server doesn't tick mock players, and some versions of Balm run the tick event with the level's tick instead. */
    private static void tick(ServerPlayer player) {
        player.doTick();
        GameEvents.onPlayerTick(player);
    }

    private static void checkAsleep(GameTestHelper helper, ServerPlayer player, long time, boolean asleep, String when) {
        at(helper, time, () -> tick(player));
        check(helper, player.isSleeping() == asleep, "should be " + (asleep ? "asleep" : "awake") + " at " + time + " " + when);
    }

    private static Attempt trySleepByNightOnly(GameTestHelper helper, Item helmet) {
        return withSettings(config -> config.sleepThroughTheDay = false, () -> trySleep(helper, Rules.DEFAULT, wearing(helmet)));
    }

    private static ServerPlayer putToSleepAt(GameTestHelper helper, long time) {
        AtomicReference<ServerPlayer> player = new AtomicReference<>();
        at(helper, time, () -> player.set(putToSleep(helper)));
        return player.get();
    }

    private static ServerPlayer putTiredPlayerToSleepByDay(GameTestHelper helper) {
        AtomicReference<ServerPlayer> player = new AtomicReference<>();
        at(helper, NOON, () -> player.set(putTiredPlayerToSleep(helper, Items.AIR)));
        return player.get();
    }

    private static void leave(GameTestHelper helper, ServerPlayer player) {
        if (player.isSleeping()) {
            player.stopSleepInBed(true, true);
        }
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    /** Adds a player to the server, standing next to the test's bed. The test has to remove them. */
    private static SurvivalPlayer joinInSurvival(GameTestHelper helper) {
        // Unlike in creative mode, a monster that the night left behind near the bed would keep them awake.
        helper.getLevel().getEntitiesOfClass(Monster.class, new AABB(helper.absolutePos(BED_HEAD)).inflate(16))
                .forEach(Monster::discard);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "survival-player"), false);
        SurvivalPlayer player = new SurvivalPlayer(helper.getLevel(), cookie);
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        player.channel = new EmbeddedChannel(connection);
        helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        BlockPos spot = helper.absolutePos(PLAYER);
        player.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        return player;
    }

    /** A mock player like the game's own, but in survival mode, who remembers what it says above their hotbar. */
    private static final class SurvivalPlayer extends ServerPlayer {
        final List<String> messages = new ArrayList<>();
        /** Everything the server sends to this player ends up in here. */
        EmbeddedChannel channel;

        private SurvivalPlayer(ServerLevel level, CommonListenerCookie cookie) {
            super(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        }

        @Override
        public void sendOverlayMessage(Component message) {
            messages.add(message.getString());
            super.sendOverlayMessage(message);
        }

        /** The blocks that sparkled for this player since the last time. */
        List<BlockPos> sparkles() {
            List<BlockPos> blocks = new ArrayList<>();
            // The server holds packets back until the end of its tick.
            channel.flush();
            for (Object packet = channel.readOutbound(); packet != null; packet = channel.readOutbound()) {
                if (packet instanceof ClientboundLevelParticlesPacket particle) {
                    blocks.add(BlockPos.containing(particle.getX(), particle.getY(), particle.getZ()));
                }
            }
            return blocks;
        }
    }

    /**
     * Dimension types in the sleep_in_darkness:ignores_light tag skip the check. The gametest data adds the Nether to
     * it, and leaves the Overworld out.
     */
    public static void dimensionTagSkipsTheCheck(GameTestHelper helper) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        check(helper, nether != null, "the Nether isn't loaded");
        Verdict inTheNether = LightCheck.check(nether, BlockPos.ZERO, new LightCheck.Sleeper(15, false), config, 0).verdict();
        check(helper, inTheNether == Verdict.DIMENSION_IGNORES_LIGHT,
                "the light shouldn't matter in a tagged dimension, but it's " + inTheNether);

        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(15), 14))
                .thenExecute(() -> {
                    Verdict inTheOverworld = lightCheck(helper, Rules.DEFAULT, 0).verdict();
                    check(helper, inTheOverworld == Verdict.TOO_BRIGHT,
                            "the Overworld isn't tagged, so a bright bed should be too bright, not " + inTheOverworld);
                })
                .thenSucceed();
    }

    /** The bed tooltip shows the verdict with the light level and the limit it's held against. */
    public static void bedTooltipShowsTheLight(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> {
                    checkTooltip(helper, Rules.DEFAULT, 0, "Dark enough to sleep (4/7)");
                    // With a tighter block light limit, that's the one with the least room left.
                    checkTooltip(helper, Rules.limits(7, 5, 15), 0, "Dark enough to sleep (4/5)");
                    checkTooltip(helper, Rules.limits(3, 15, 15), 0, "Too bright (4/3)");
                    checkTooltip(helper, Rules.limits(15, 3, 15), 0, "Too much block light (4/3)");
                    checkTooltip(helper, Rules.DEFAULT.withHeldLight(), 14, "Too bright with a light in hand (14/7)");
                    checkTooltip(helper, Rules.DEFAULT.withHeldLight(), 6, "Dark enough to sleep (6/7)");
                })
                .thenSucceed();
    }

    /** By day, the tooltip of a bed that's only too bright because of the sun shows the light it will have at night. */
    public static void bedTooltipByDayShowsTheNight(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    int moonlight = light(helper);
                    checkTooltipByDay(helper, 7, false, "Dark enough at night (" + moonlight + "/7)");
                    checkTooltipByDay(helper, moonlight - 1, false, "Too bright (" + moonlight + "/" + (moonlight - 1) + ")");
                    checkTooltipByDay(helper, moonlight - 1, true, "Your sleep mask keeps the light out");
                    checkTooltipByDay(helper, 7, true, "Your sleep mask keeps the light out");
                    checkTooltip(helper, config -> config.sleepThroughTheDay = false, true,
                            "Dark enough at night (" + moonlight + "/7)");
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> {
                    // No daylight gets in here, so night or day makes no difference.
                    checkTooltipByDay(helper, 7, false, "Dark enough to sleep (4/7)");
                    checkTooltipByDay(helper, 3, false, "Too bright (4/3)");
                })
                .thenSucceed();
    }

    /** With moonPhasesMatter on, the tooltip says so when the moon is what makes a bed too bright. */
    public static void bedTooltipBlamesTheMoon(GameTestHelper helper) {
        int night = LightCheck.NIGHT_SKY_DARKEN;
        int fullMoon = LightCheck.withMoon(night, 0, false, new SleepInDarknessConfig());
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    checkMoonTooltip(helper, 7, 15, true, 0, 0, "Too bright under a full moon (10/7)");
                    checkMoonTooltip(helper, 7, 15, false, fullMoon, 0, "Too bright under a full moon (10/7)");
                    checkMoonTooltip(helper, 15, 7, false, fullMoon, 0, "Too bright under a full moon (10/7)");
                    checkMoonTooltip(helper, 7, 15, true, 0, 1, "Too bright in the moonlight (8/7)");
                    checkMoonTooltip(helper, 7, 15, true, 0, 2, "Dark enough at night (5/7)");
                    // At sunset the bed is still too bright, but the sky gets darker.
                    checkMoonTooltip(helper, 7, 15, false, 4, 2, "Dark enough at night (5/7)");
                    // Behind rain clouds the moon doesn't count, and a usual night can be too bright by itself.
                    checkMoonTooltip(helper, 3, 15, false, night, 0, "Too bright (4/3)");
                    check(helper, SleepInDarknessTexts.sleepProblem(new LightCheck.Result(Verdict.TOO_BRIGHT_UNDER_FULL_MOON, 10, 7),
                            new SleepInDarknessConfig()).getString().equals("It's too bright to fall asleep here"),
                            "the message shouldn't mention the moon");
                })
                // With a lamp by the bed it would be too bright without the moon as well.
                .thenWaitUntil(() -> {
                    build(helper, new Room(false, 10));
                    check(helper, blockLight(helper) == 9 && skyLight(helper) == 15, "waiting for the lamp and the sky");
                })
                .thenExecute(() -> checkMoonTooltip(helper, 7, 15, true, 0, 0, "Too bright (10/7)"))
                .thenSucceed();
    }

    /** Checks the tooltip with moonPhasesMatter on, for a given sky darkening and phase of the moon. */
    private static void checkMoonTooltip(GameTestHelper helper, int maxLight, int maxSkyLight, boolean day, int skyDarken,
                                         int moonPhase, String expected) {
        SleepInDarknessConfig config = new SleepInDarknessConfig();
        config.maxLightLevel = maxLight;
        config.maxSkyLightLevel = maxSkyLight;
        config.moonPhasesMatter = true;
        checkText(helper, SleepInDarknessTexts.tooltip(LightCheck.preview(helper.getLevel(), helper.absolutePos(BED_HEAD),
                LightCheck.Sleeper.EMPTY_HANDED, config, day, skyDarken, moonPhase)), expected);
    }

    /** If a block makes a bed too bright, the tooltip names it on a second line. */
    public static void bedTooltipNamesTheLightSource(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.TORCH, Blocks.AIR, 13))
                .thenExecute(() -> {
                    checkTooltipLines(helper, 7, Items.AIR, List.of("Too bright (13/7)", "Light source: Torch"));
                    checkTooltipLines(helper, 13, Items.AIR, List.of("Dark enough to sleep (13/13)"));
                    checkTooltipLines(helper, 7, Items.CARVED_PUMPKIN, List.of("Your sleep mask keeps the light out"));
                })
                .thenSucceed();
    }

    /** Checks every line of the tooltip on both halves of the bed, for a player with this on their head. */
    private static void checkTooltipLines(GameTestHelper helper, int maxLightLevel, Item helmet, List<String> expected) {
        checkTooltipLines(helper, config -> config.maxLightLevel = maxLightLevel, helmet, expected);
    }

    private static void checkTooltipLines(GameTestHelper helper, Consumer<SleepInDarknessConfig> settings, Item helmet, List<String> expected) {
        SurvivalPlayer player = joinInSurvival(helper);
        try {
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
            for (BlockPos half : List.of(BED_HEAD, BED_FOOT)) {
                List<String> lines = withSettings(config -> {
                    copySettings(new SleepInDarknessConfig(), config);
                    settings.accept(config);
                }, () -> BedTooltip.lines(player, helper.absolutePos(half), helper.getBlockState(half)).stream()
                        .map(Component::getString).toList());
                check(helper, lines.equals(expected), "the tooltip should say " + expected + ", not " + lines);
            }
        } finally {
            leave(helper, player);
        }
    }

    /** The messages leave out the light level unless showLightLevelInMessage is on. */
    public static void messageShowsTheLightIfAsked(GameTestHelper helper) {
        LightCheck.Result tooBright = new LightCheck.Result(Verdict.TOO_BRIGHT, 11, 7);
        LightCheck.Result holdingLight = new LightCheck.Result(Verdict.HOLDING_LIGHT, 14, 7);
        SleepInDarknessConfig config = new SleepInDarknessConfig();
        checkText(helper, SleepInDarknessTexts.sleepProblem(tooBright, config), "It's too bright to fall asleep here");
        checkText(helper, SleepInDarknessTexts.sleepProblem(holdingLight, config), "Put your light away to fall asleep");
        checkText(helper, SleepInDarknessTexts.wokenUp(tooBright, config), "The light woke you up");

        config.showLightLevelInMessage = true;
        checkText(helper, SleepInDarknessTexts.sleepProblem(tooBright, config), "It's too bright to fall asleep here (11/7)");
        checkText(helper, SleepInDarknessTexts.sleepProblem(holdingLight, config), "Put your light away to fall asleep (14/7)");
        checkText(helper, SleepInDarknessTexts.wokenUp(tooBright, config), "The light woke you up (11/7)");
        helper.succeed();
    }

    /** The messages name the block that lights up the bed, and only if it's a block that keeps you awake. */
    public static void messageNamesTheLightSource(GameTestHelper helper) {
        String tooBright = "It's too bright to fall asleep here";
        AtomicReference<SurvivalPlayer> sleeper = new AtomicReference<>();
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.TORCH, Blocks.AIR, 13))
                .thenExecute(() -> {
                    checkMessage(helper, "next to a torch", tooBright + ". Light source: Torch", config -> {
                    });
                    checkMessage(helper, "next to a torch", tooBright + " (13/7). Light source: Torch",
                            config -> config.showLightLevelInMessage = true);
                    checkMessage(helper, "with a block light limit", tooBright + ". Light source: Torch", config -> {
                        config.maxLightLevel = 15;
                        config.maxBlockLightLevel = 12;
                    });
                    at(helper, NOON, () -> checkMessage(helper, "next to a torch at noon", tooBright + ". Light source: Torch",
                            config -> {
                            }));
                })
                // The redstone torch is closer to the bed, but the glowstone is what lights it up.
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.REDSTONE_TORCH, Blocks.GLOWSTONE, 12))
                .thenExecute(() -> checkMessage(helper, "with two lights", tooBright + ". Light source: Glowstone", config -> {
                }))
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    sleeper.set(joinInSurvival(helper));
                    helper.useBlock(BED_HEAD, sleeper.get());
                    check(helper, sleeper.get().isSleeping(), "should fall asleep in the dark, but it says " + sleeper.get().messages);
                })
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.TORCH, Blocks.AIR, 13))
                .thenExecute(() -> {
                    SurvivalPlayer player = sleeper.get();
                    try {
                        withSettings(config -> config.lightWakesYouUp = true, () -> {
                            GameEvents.onPlayerTick(player);
                            return null;
                        });
                        check(helper, !player.isSleeping() && player.messages.contains("The light woke you up. Light source: Torch"),
                                "it should say that the torch woke you up, not " + player.messages);
                    } finally {
                        leave(helper, player);
                    }
                })
                .thenSucceed();
    }

    /** A solid block that glows keeps out a brighter light behind it, so that one isn't what lights up the bed. */
    public static void lightBehindALampIsNotNamed(GameTestHelper helper) {
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    // The sculk catalyst is brighter than the magma block, but its light can't get into the room.
                    roomIsLitBy(helper, Blocks.MAGMA_BLOCK, Blocks.SCULK_CATALYST, Blocks.AIR, 2);
                    check(helper, helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(BEHIND_LAMP)) == 6,
                            "waiting for the light behind the magma block");
                })
                .thenExecute(() -> checkMessage(helper, "next to a magma block",
                        "It's too bright to fall asleep here. Light source: Magma Block", config -> config.maxLightLevel = 1))
                .thenSucceed();
    }

    /** The block that keeps you awake sparkles, for you alone, and nothing does if it isn't a block's fault. */
    public static void lightSourceSparkles(GameTestHelper helper) {
        AtomicReference<SurvivalPlayer> sleeper = new AtomicReference<>();
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.TORCH, Blocks.AIR, 13))
                .thenExecute(() -> {
                    checkSparkles(helper, "next to a torch", Items.AIR, List.of(helper.absolutePos(LAMP)));
                    checkSparkles(helper, "with a sleep mask on", Items.CARVED_PUMPKIN, List.of());
                })
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.REDSTONE_TORCH, Blocks.GLOWSTONE, 12))
                .thenExecute(() -> checkSparkles(helper, "with two lights", Items.AIR, List.of(helper.absolutePos(CORNER))))
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    checkSparkles(helper, "in the dark", Items.AIR, List.of());
                    sleeper.set(joinInSurvival(helper));
                    helper.useBlock(BED_HEAD, sleeper.get());
                    check(helper, sleeper.get().isSleeping(), "should fall asleep in the dark, but it says " + sleeper.get().messages);
                })
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.TORCH, Blocks.AIR, 13))
                .thenExecute(() -> {
                    SurvivalPlayer player = sleeper.get();
                    try {
                        // Another test may have turned lightWakesYouUp on for a moment and woken them already.
                        withSettings(config -> config.lightWakesYouUp = true, () -> {
                            GameEvents.onPlayerTick(player);
                            return null;
                        });
                        List<BlockPos> sparkles = player.sparkles();
                        check(helper, !player.isSleeping() && sparkles.equals(List.of(helper.absolutePos(LAMP))),
                                "the torch that wakes you up should sparkle, not " + sparkles);
                    } finally {
                        leave(helper, player);
                    }
                })
                .thenSucceed();
    }

    /** Checks which blocks sparkle for a player who tries to sleep with this on their head, and that nobody else sees it. */
    private static void checkSparkles(GameTestHelper helper, String when, Item helmet, List<BlockPos> expected) {
        SurvivalPlayer player = joinInSurvival(helper);
        SurvivalPlayer bystander = joinInSurvival(helper);
        try {
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
            player.sparkles();
            bystander.sparkles();
            withSettings(config -> copySettings(new SleepInDarknessConfig(), config), () -> {
                helper.useBlock(BED_HEAD, player);
                return null;
            });
            List<BlockPos> sparkles = player.sparkles();
            check(helper, sparkles.equals(expected), when + " " + expected + " should sparkle, not " + sparkles);
            check(helper, bystander.sparkles().isEmpty(), when + " nothing should sparkle for someone else");
        } finally {
            leave(helper, player);
            leave(helper, bystander);
        }
    }

    /**
     * If several lights are too bright for the bed, the message counts the others and they all sparkle. Lights that are too
     * far away or behind something don't count, since the player can leave them where they are.
     */
    public static void messageCountsTheOtherLights(GameTestHelper helper) {
        String torch = "It's too bright to fall asleep here. Light source: Torch";
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                // At the bed, the torch is at light level 13 and the glowstone at 12.
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.TORCH, Blocks.GLOWSTONE, 13))
                .thenExecute(() -> {
                    checkMessage(helper, "with two lights", torch + ", and 1 more", config -> {
                    });
                    checkMessage(helper, "with one light within the limit", torch, config -> config.maxLightLevel = 12);
                    checkMessage(helper, "with one light within the block light limit", torch, config -> {
                        config.maxLightLevel = 15;
                        config.maxBlockLightLevel = 12;
                    });
                    checkSparkles(helper, "with two lights", Items.AIR,
                            List.of(helper.absolutePos(LAMP), helper.absolutePos(CORNER)));
                })
                .thenWaitUntil(() -> roomIsLitBy(helper, Blocks.TORCH, Blocks.AIR, 13))
                // A glowstone in the ceiling above the bed, with a slab below it that keeps the light in.
                .thenExecute(() -> {
                    place(helper, ABOVE_BED, Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                    place(helper, CEILING, Blocks.GLOWSTONE.defaultBlockState());
                })
                .thenWaitUntil(() -> {
                    check(helper, blockLightAt(helper, CEILING) == 15, "waiting for the glowstone to light up");
                    check(helper, blockLightAt(helper, ABOVE_BED) == 12, "waiting for the slab to keep the light out");
                })
                .thenExecute(() -> checkMessage(helper, "with a light behind a slab", torch, config -> {
                }))
                .thenExecute(() -> place(helper, ABOVE_BED, Blocks.AIR.defaultBlockState()))
                .thenWaitUntil(() -> check(helper, blockLightAt(helper, ABOVE_BED) == 14, "waiting for the glowstone to light the room"))
                // Now both are at light level 13 at the bed, and the one above it is found first.
                .thenExecute(() -> checkMessage(helper, "without the slab",
                        "It's too bright to fall asleep here. Light source: Glowstone, and 1 more", config -> {
                        }))
                .thenSucceed();
    }

    private static int blockLightAt(GameTestHelper helper, BlockPos pos) {
        return helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(pos));
    }

    /** Where the time of day doesn't change, the message doesn't tell you to wait until it gets dark. */
    public static void stoppedTimeNeverGetsDark(GameTestHelper helper) {
        String tooBright = "It's too bright to fall asleep here";
        String sky = ". Light source: Sky";
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> at(helper, NOON, () -> {
                    whileTimeAdvances(helper, true, () -> {
                        checkMessage(helper, "while time advances", tooBright + " until it gets dark", config -> {
                        });
                        whileClockIsPaused(helper, () -> checkMessage(helper, "with the clock paused", tooBright + sky, config -> {
                        }));
                    });
                    whileTimeAdvances(helper, false, () -> checkMessage(helper, "while time stands still", tooBright + sky, config -> {
                    }));
                }))
                .thenSucceed();
    }

    /** Where the time of day doesn't change, the tooltip doesn't promise that the bed will be dark enough at night either. */
    public static void stoppedTimeBedTooltip(GameTestHelper helper) {
        List<String> tooBright = List.of("Too bright (15/7)", "Light source: Sky");
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    String moonlight = "(" + light(helper) + "/7)";
                    at(helper, NOON, () -> {
                        whileTimeAdvances(helper, true, () -> {
                            checkTooltipLines(helper, 7, Items.AIR, List.of("Dark enough at night " + moonlight));
                            whileClockIsPaused(helper, () -> checkTooltipLines(helper, 7, Items.AIR, tooBright));
                        });
                        whileTimeAdvances(helper, false, () -> checkTooltipLines(helper, 7, Items.AIR, tooBright));
                    });
                    // If it's always night, the bed is as dark as it gets, and the moon stays where it is.
                    whileTimeAdvances(helper, false, () -> {
                        checkTooltipLines(helper, 7, Items.AIR, List.of("Dark enough to sleep " + moonlight));
                        checkTooltipLines(helper, config -> config.moonPhasesMatter = true, Items.AIR,
                                List.of("Too bright under a full moon (10/7)"));
                    });
                })
                .thenSucceed();
    }

    /** If it's the sky that makes a bed too bright, and not a block, the message and the tooltip say that. */
    public static void messageNamesTheSky(GameTestHelper helper) {
        String tooBright = "It's too bright to fall asleep here";
        Consumer<SleepInDarknessConfig> noSkyLight = config -> {
            config.maxLightLevel = 15;
            config.maxSkyLightLevel = 0;
        };
        Consumer<SleepInDarknessConfig> moon = config -> config.moonPhasesMatter = true;
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    int night = light(helper);
                    checkMessage(helper, "with a sky light limit", tooBright + ". Light source: Sky", noSkyLight);
                    checkMessage(helper, "with a sky light limit", tooBright + " (" + night + "/0). Light source: Sky",
                            noSkyLight.andThen(config -> config.showLightLevelInMessage = true));
                    checkMessage(helper, "under a full moon", tooBright + ". Light source: Full moon", moon);
                    checkMessage(helper, "under a full moon with a sky light limit", tooBright + ". Light source: Full moon",
                            noSkyLight.andThen(moon));
                    checkTooltipLines(helper, 3, Items.AIR, List.of("Too bright (" + night + "/3)", "Light source: Sky"));
                    // The first lines say it already.
                    checkTooltipLines(helper, noSkyLight, Items.AIR, List.of("Too much sky light (" + night + "/0)"));
                    checkTooltipLines(helper, moon, Items.AIR, List.of("Too bright under a full moon (10/7)"));

                    // Back within the same tick, because every running test shares the time and the weather.
                    skipTo(helper, MIDNIGHT + DAY_LENGTH);
                    try {
                        checkMessage(helper, "the night after a full moon", tooBright + ". Light source: Moon", moon);
                    } finally {
                        skipTo(helper, MIDNIGHT);
                    }
                    float rain = helper.getLevel().getRainLevel(1);
                    helper.getLevel().setRainLevel(1);
                    try {
                        checkMessage(helper, "with the moon behind rain clouds", tooBright + ". Light source: Sky",
                                moon.andThen(noSkyLight));
                    } finally {
                        helper.getLevel().setRainLevel(rain);
                    }
                })
                // With a lamp by the bed as well, it's the lamp you can do something about.
                .thenWaitUntil(() -> {
                    build(helper, false, Blocks.TORCH.defaultBlockState());
                    waitForNight(helper);
                    check(helper, blockLight(helper) == 13 && skyLight(helper) == 15, "waiting for the torch and the sky");
                })
                .thenExecute(() -> {
                    checkMessage(helper, "next to a torch", tooBright + ". Light source: Torch", moon);
                    checkTooltipLines(helper, 7, Items.AIR, List.of("Too bright (13/7)", "Light source: Torch"));
                    checkMessage(helper, "next to a torch that isn't too bright", tooBright + ". Light source: Sky", noSkyLight);
                })
                .thenSucceed();
    }

    /** Runs something with the game rule for the passing of time on or off, and puts it back right after. */
    private static void whileTimeAdvances(GameTestHelper helper, boolean advances, Runnable action) {
        GameRules rules = helper.getLevel().getGameRules();
        boolean before = rules.get(GameRules.ADVANCE_TIME);
        try {
            rules.set(GameRules.ADVANCE_TIME, advances, helper.getLevel().getServer());
            action.run();
        } finally {
            rules.set(GameRules.ADVANCE_TIME, before, helper.getLevel().getServer());
        }
    }

    /** Runs something with the level's clock paused, the way a command can, and lets it run again right after. */
    private static void whileClockIsPaused(GameTestHelper helper, Runnable action) {
        ServerClockManager clocks = helper.getLevel().getServer().clockManager();
        Holder<WorldClock> clock = helper.getLevel().dimensionType().defaultClock().orElseThrow();
        try {
            clocks.setPaused(clock, true);
            action.run();
        } finally {
            clocks.setPaused(clock, false);
        }
    }

    /** In the Nether and the End beds blow up, so the tooltip shouldn't say it's dark enough to sleep in one. */
    public static void noBedTooltipWhereBedsBlowUp(GameTestHelper helper) {
        BlockState bed = Blocks.RED_BED.defaultBlockState();
        for (ServerLevel level : List.of(helper.getLevel().getServer().getLevel(Level.NETHER), helper.getLevel().getServer().getLevel(Level.END))) {
            SurvivalPlayer player = new SurvivalPlayer(level, CommonListenerCookie.createInitial(
                    new GameProfile(UUID.randomUUID(), "survival-player"), false));
            List<String> lines = BedTooltip.lines(player, BlockPos.ZERO, bed).stream().map(Component::getString).toList();
            check(helper, lines.isEmpty(), "a bed that blows up shouldn't have a tooltip, but it says " + lines);
        }
        helper.succeed();
    }

    /** While it rains, the full moon doesn't make a night under the open sky any more restless than a usual one. */
    public static void rainHidesTheMoonAllNight(GameTestHelper helper) {
        Consumer<SleepInDarknessConfig> settings = config -> {
            config.moonPhasesMatter = true;
            config.restlessNights = true;
            config.restlessNightsLightLevel = 5;
        };
        helper.setTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> openRoomIsReady(helper))
                .thenExecute(() -> {
                    check(helper, effectsInTheMorning(helper, settings, Items.AIR, DAY_LENGTH).containsKey(MobEffects.SLOWNESS),
                            "a full moon, light level 10, should make the night restless");
                    // Back within the same tick, because every running test shares the weather.
                    float rain = helper.getLevel().getRainLevel(1);
                    helper.getLevel().setRainLevel(1);
                    try {
                        check(helper, !effectsInTheMorning(helper, settings, Items.AIR, DAY_LENGTH).containsKey(MobEffects.SLOWNESS),
                                "with the moon behind rain clouds, light level 4, the night shouldn't be restless");
                    } finally {
                        helper.getLevel().setRainLevel(rain);
                    }
                })
                .thenSucceed();
    }

    /** Like {@link #roomIsReady}, for a room with these blocks next to the bed's head and in the corner on that side. */
    private static void roomIsLitBy(GameTestHelper helper, Block nextToBed, Block inCorner, int expectedLight) {
        roomIsLitBy(helper, nextToBed, Blocks.STONE, inCorner, expectedLight);
    }

    /** The same, with this block in the wall behind the one next to the bed's head. */
    private static void roomIsLitBy(GameTestHelper helper, Block nextToBed, Block behindIt, Block inCorner, int expectedLight) {
        build(helper, true, nextToBed.defaultBlockState());
        place(helper, BEHIND_LAMP, behindIt.defaultBlockState());
        place(helper, CORNER, inCorner.defaultBlockState());
        waitForNight(helper);
        check(helper, skyLight(helper) == 0, "waiting for the ceiling to keep the sky light out");
        check(helper, blockLight(helper) == expectedLight,
                "waiting for light level " + expectedLight + " at the bed, it's " + blockLight(helper));
    }

    /**
     * The English fallback of every text matches en_us.json, and every translation is valid JSON with only known keys
     * and the same placeholders as the English text.
     */
    public static void textsMatchTheTranslations(GameTestHelper helper) {
        JsonObject english = readJson(helper, "/assets/sleep_in_darkness/lang/en_us.json");
        for (Map.Entry<String, String> fallback : SleepInDarknessTexts.FALLBACKS.entrySet()) {
            check(helper, english.has(fallback.getKey()), "en_us.json is missing " + fallback.getKey());
            check(helper, english.get(fallback.getKey()).getAsString().equals(fallback.getValue()),
                    "the fallback for " + fallback.getKey() + " doesn't match en_us.json");
        }

        for (String advancement : List.of("lights_out", "beauty_sleep", "under_the_stars", "night_shift", "rude_awakening")) {
            JsonObject display = readJson(helper, "/data/sleep_in_darkness/advancement/" + advancement + ".json").getAsJsonObject("display");
            for (String part : List.of("title", "description")) {
                JsonObject text = display.getAsJsonObject(part);
                check(helper, english.get(text.get("translate").getAsString()).getAsString().equals(text.get("fallback").getAsString()),
                        "the fallback for the " + advancement + " " + part + " doesn't match en_us.json");
            }
        }

        for (String language : LANGUAGES) {
            JsonObject translation = readJson(helper, "/assets/sleep_in_darkness/lang/" + language + ".json");
            for (Map.Entry<String, JsonElement> entry : translation.entrySet()) {
                String key = entry.getKey();
                check(helper, english.has(key), language + ".json has a key en_us.json doesn't: " + key);
                check(helper, placeholders(entry.getValue().getAsString()) == placeholders(english.get(key).getAsString()),
                        language + ".json has the wrong number of placeholders in " + key);
            }
        }
        helper.succeed();
    }

    /** Every option is synced, so the bed tooltip on a player's screen uses the server's limits. */
    public static void configIsSyncedToPlayers(GameTestHelper helper) {
        for (ConfiguredProperty<?> property : Balm.config().getSchema(SleepInDarknessConfig.class).rootProperties()) {
            check(helper, property.synced(), property.name() + " isn't synced to players");
        }
        helper.succeed();
    }

    /**
     * Builds a room with a ceiling (only the blocks that differ, so it's cheap to repeat), then checks that it's night,
     * that the ceiling keeps all sky light out and that the lamp's light at the bed has settled at the expected level.
     * Use it with thenWaitUntil: building again on every tick puts back anything the test framework clears while it
     * places the test structures.
     */
    private static void roomIsReady(GameTestHelper helper, Room room, int expectedLight) {
        build(helper, room);
        waitForNight(helper);
        check(helper, skyLight(helper) == 0, "waiting for the ceiling to keep the sky light out");
        check(helper, blockLight(helper) == expectedLight,
                "waiting for light level " + expectedLight + " at the bed, it's " + blockLight(helper));
    }

    /** Like {@link #roomIsReady}, for a room without a ceiling or lamp, where the moonlight is what lights the bed. */
    private static void openRoomIsReady(GameTestHelper helper) {
        build(helper, new Room(false, 0));
        waitForNight(helper);
        check(helper, skyLight(helper) == 15, "waiting for the open sky to light the bed");
        // Light from outside the room, like the beacons older versions put on finished tests, is fine as long as the
        // moonlight is brighter.
        check(helper, light(helper) > blockLight(helper), "waiting for the moonlight to outshine block light "
                + blockLight(helper) + " at the bed");
    }

    private static void build(GameTestHelper helper, Room room) {
        build(helper, room.roof(), room.lamp() == 0
                ? Blocks.AIR.defaultBlockState()
                : Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, room.lamp()));
        place(helper, CORNER, Blocks.AIR.defaultBlockState());
        place(helper, BEHIND_LAMP, Blocks.STONE.defaultBlockState());
    }

    /**
     * Leaves the corner and the wall behind the lamp alone, since taking away a light and putting it back on every tick
     * would keep the light from settling.
     */
    private static void build(GameTestHelper helper, boolean roof, BlockState lamp) {
        for (int x = 0; x <= 4; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = 0; z <= 4; z++) {
                    boolean wall = x == 0 || x == 4 || z == 0 || z == 4 || y == 0 || (y == 3 && roof);
                    if (List.of(CORNER, LAMP, BEHIND_LAMP).contains(new BlockPos(x, y, z))) {
                        continue;
                    }
                    place(helper, new BlockPos(x, y, z), (wall ? Blocks.STONE : Blocks.AIR).defaultBlockState());
                }
            }
        }
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        place(helper, BED_FOOT, bed.setValue(BedBlock.PART, BedPart.FOOT));
        place(helper, BED_HEAD, bed.setValue(BedBlock.PART, BedPart.HEAD));
        place(helper, LAMP, lamp);
    }

    private static void place(GameTestHelper helper, BlockPos pos, BlockState state) {
        if (!helper.getBlockState(pos).equals(state)) {
            helper.setBlock(pos, state);
        }
    }

    private static Attempt trySleep(GameTestHelper helper, Rules rules) {
        return trySleep(helper, rules, player -> {
        });
    }

    /** Has a fresh mock player try to sleep in the bed with the given rules, then wakes and removes them. */
    @SuppressWarnings("removal")
    private static Attempt trySleep(GameTestHelper helper, Rules rules, Consumer<ServerPlayer> setup) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        Rules saved = Rules.of(config);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        try {
            rules.applyTo(config);
            BlockPos spot = helper.absolutePos(PLAYER);
            player.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
            setup.accept(player);
            Verdict verdict = LightCheck.check(player, helper.absolutePos(BED_HEAD)).verdict();
            helper.useBlock(BED_HEAD, player);
            return new Attempt(player.isSleeping(), hasAdvancement(helper, player, "lights_out"),
                    hasAdvancement(helper, player, "beauty_sleep"), hasAdvancement(helper, player, "under_the_stars"),
                    hasSpawnAtBed(helper, player), verdict);
        } finally {
            saved.applyTo(config);
            if (player.isSleeping()) {
                player.stopSleepInBed(true, true);
            }
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
    }

    private static Consumer<ServerPlayer> holding(Item mainHand, Item offHand) {
        return player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(mainHand));
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(offHand));
        };
    }

    private static Consumer<ServerPlayer> wearing(Item helmet) {
        return player -> player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
    }

    /** Puts a fresh mock player to sleep in the bed, which has to be dark enough. The test has to remove them. */
    @SuppressWarnings("removal")
    private static ServerPlayer putToSleep(GameTestHelper helper) {
        return putToSleep(helper, player -> {
        });
    }

    private static ServerPlayer putToSleep(GameTestHelper helper, Consumer<ServerPlayer> setup) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos spot = helper.absolutePos(PLAYER);
        player.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        setup.accept(player);
        SleepInDarknessConfig config = SleepInDarkness.config();
        Rules saved = Rules.of(config);
        try {
            Rules.DEFAULT.applyTo(config);
            helper.useBlock(BED_HEAD, player);
        } finally {
            saved.applyTo(config);
        }
        if (!player.isSleeping()) {
            // An awake player would keep the other tests from skipping the night.
            BlockPos bed = helper.absolutePos(BED_HEAD);
            String light = lightCheck(helper, Rules.DEFAULT, 0).toString();
            List<Monster> monsters = helper.getLevel().getEntitiesOfClass(Monster.class, new AABB(bed).inflate(8));
            helper.getLevel().getServer().getPlayerList().remove(player);
            check(helper, false, "should fall asleep in the dark, but the light is " + light + " and the monsters nearby are " + monsters);
        }
        return player;
    }

    /**
     * Runs something with other settings and puts every setting back right after, since every running test shares them.
     * Not back to the default: the test that sleeps through a whole night may need another value.
     */
    private static <T> T withSettings(Consumer<SleepInDarknessConfig> settings, Supplier<T> action) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        SleepInDarknessConfig saved = new SleepInDarknessConfig();
        copySettings(config, saved);
        try {
            settings.accept(config);
            return action.get();
        } finally {
            copySettings(saved, config);
        }
    }

    private static void copySettings(SleepInDarknessConfig from, SleepInDarknessConfig to) {
        try {
            for (Field setting : SleepInDarknessConfig.class.getFields()) {
                setting.set(to, setting.get(from));
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Runs the light check on the bed with the given rules and a light of {@code heldLight} in hand. */
    private static LightCheck.Result lightCheck(GameTestHelper helper, Rules rules, int heldLight) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        Rules saved = Rules.of(config);
        try {
            rules.applyTo(config);
            return LightCheck.check(helper.getLevel(), helper.absolutePos(BED_HEAD),
                    new LightCheck.Sleeper(rules.heldLight() ? heldLight : 0, false), config, helper.getLevel().getSkyDarken());
        } finally {
            saved.applyTo(config);
        }
    }

    private static void checkTooltip(GameTestHelper helper, Rules rules, int heldLight, String expected) {
        checkText(helper, SleepInDarknessTexts.tooltip(lightCheck(helper, rules, heldLight)), expected);
    }

    /** Checks the tooltip at noon, without changing the time, which every running test shares. */
    private static void checkTooltipByDay(GameTestHelper helper, int maxLightLevel, boolean sleepMask, String expected) {
        checkTooltip(helper, config -> config.maxLightLevel = maxLightLevel, sleepMask, expected);
    }

    private static void checkTooltip(GameTestHelper helper, Consumer<SleepInDarknessConfig> settings, boolean sleepMask, String expected) {
        SleepInDarknessConfig config = new SleepInDarknessConfig();
        settings.accept(config);
        checkText(helper, SleepInDarknessTexts.tooltip(LightCheck.preview(helper.getLevel(), helper.absolutePos(BED_HEAD),
                new LightCheck.Sleeper(0, sleepMask), config, true, 0, 0)), expected);
    }

    private static void checkText(GameTestHelper helper, Component text, String expected) {
        check(helper, text.getString().equals(expected), "it should say \"" + expected + "\", not \"" + text.getString() + "\"");
    }

    private static boolean hasAdvancement(GameTestHelper helper, ServerPlayer player, String name) {
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(SleepInDarkness.id(name));
        check(helper, advancement != null, "the " + name + " advancement isn't loaded");
        return player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    private static boolean hasSpawnAtBed(GameTestHelper helper, ServerPlayer player) {
        ServerPlayer.RespawnConfig respawn = player.getRespawnConfig();
        return respawn != null && respawn.respawnData().pos().equals(helper.absolutePos(BED_HEAD));
    }

    /** Reads a JSON file from the mod's resources. */
    private static JsonObject readJson(GameTestHelper helper, String path) {
        try (InputStream stream = SleepInDarkness.class.getResourceAsStream(path)) {
            check(helper, stream != null, path + " is missing");
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            throw helper.assertionException(Component.literal("can't read " + path + ": " + e.getMessage()));
        }
    }

    private static final Pattern PLACEHOLDER = Pattern.compile("%(\\d+\\$)?s");

    private static int placeholders(String text) {
        Matcher matcher = PLACEHOLDER.matcher(text);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    /** The light level at the bed's head: the brighter of block light and sky light, as the game counts it. */
    private static int light(GameTestHelper helper) {
        return helper.getLevel().getMaxLocalRawBrightness(helper.absolutePos(BED_HEAD));
    }

    private static int blockLight(GameTestHelper helper) {
        return helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(BED_HEAD));
    }

    /** The sky light at the bed's head before it's dimmed for the time of day: 0 means no sky light reaches it at all. */
    private static int skyLight(GameTestHelper helper) {
        return helper.getLevel().getBrightness(LightLayer.SKY, helper.absolutePos(BED_HEAD));
    }

    private static void waitForNight(GameTestHelper helper) {
        // Not only dark enough to sleep: the sky has to be as dark as it gets.
        check(helper, helper.getLevel().getSkyDarken() >= LightCheck.NIGHT_SKY_DARKEN, "waiting for night");
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, Component.literal(message));
    }

    private SleepInDarknessGameTests() {
    }
}
