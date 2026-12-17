package tech.jarno.sleep_in_darkness.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessConfig;

import java.util.UUID;

/**
 * Game tests for the light check. Each test builds a small stone room around a bed, sets the light in it and has a mock
 * player try to sleep there at midnight. Every loader has a class in its gametest source set that registers each of these
 * methods as a test, on {@link #STRUCTURE} with {@link #MAX_TICKS}. Run them all with {@code ./gradlew runGameTestServer}.
 */
public final class SleepInDarknessGameTests {

    /** While true, the hook each loader registers for the tests refuses every sleep attempt, the way another mod could. */
    public static volatile boolean otherModRefuses;

    /** An empty 5x5x5 structure: the tests build everything themselves. */
    public static final String STRUCTURE = SleepInDarkness.MOD_ID + ":empty";
    public static final int MAX_TICKS = 200;

    private static final int MIDNIGHT = 18000;

    // The room has stone walls from 0 to 4 on x and z, a floor at y 0 and a ceiling at y 3. The bed's head is next to a
    // spot for a light block, and the player stands in the opposite corner, within reach of the bed.
    private static final BlockPos BED_HEAD = new BlockPos(2, 1, 1);
    private static final BlockPos BED_FOOT = new BlockPos(2, 1, 2);
    private static final BlockPos LAMP = new BlockPos(3, 1, 1);
    private static final BlockPos PLAYER = new BlockPos(1, 1, 3);

    /** The room a test needs: whether it has a ceiling, and the level of the light block next to the bed (0 for none). */
    private record Room(boolean roof, int lamp) {
        static final Room DARK = new Room(true, 0);

        static Room lit(int lamp) {
            return new Room(true, lamp);
        }
    }

    /** The three light limits from the config. */
    private record Limits(int light, int blockLight, int skyLight) {
        static final Limits DEFAULT = new Limits(7, 15, 15);

        static Limits of(SleepInDarknessConfig config) {
            return new Limits(config.maxLightLevel, config.maxBlockLightLevel, config.maxSkyLightLevel);
        }

        void applyTo(SleepInDarknessConfig config) {
            config.maxLightLevel = light;
            config.maxBlockLightLevel = blockLight;
            config.maxSkyLightLevel = skyLight;
        }
    }

    private record Attempt(boolean slept, boolean gotLightsOut) {
    }

    /** A bed in a pitch-black room lets you sleep, and falling asleep there earns Lights Out. */
    public static void sleepsInTheDark(GameTestHelper helper) {
        helper.setDayTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    Attempt attempt = trySleep(helper, Limits.DEFAULT);
                    check(helper, attempt.slept(), "should fall asleep at light level 0");
                    check(helper, attempt.gotLightsOut(), "falling asleep at light level 0 should grant Lights Out");
                })
                .thenSucceed();
    }

    /** A light right next to the bed keeps you awake, and taking it away lets you sleep again. */
    public static void brightBedKeepsYouAwake(GameTestHelper helper) {
        helper.setDayTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(15), 14))
                .thenExecute(() -> check(helper, !trySleep(helper, Limits.DEFAULT).slept(),
                        "should stay awake at light level 14"))
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> check(helper, trySleep(helper, Limits.DEFAULT).slept(),
                        "should fall asleep once the light is gone"))
                .thenSucceed();
    }

    /** maxLightLevel itself is still dark enough, one more is not, and Lights Out needs complete darkness. */
    public static void lightLimitIsInclusive(GameTestHelper helper) {
        helper.setDayTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(8), 7))
                .thenExecute(() -> {
                    Attempt attempt = trySleep(helper, Limits.DEFAULT);
                    check(helper, attempt.slept(), "should fall asleep at light level 7 with maxLightLevel 7");
                    check(helper, !attempt.gotLightsOut(), "Lights Out should need light level 0, not 7");
                })
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(9), 8))
                .thenExecute(() -> check(helper, !trySleep(helper, Limits.DEFAULT).slept(),
                        "should stay awake at light level 8 with maxLightLevel 7"))
                .thenSucceed();
    }

    /** maxBlockLightLevel limits block light on its own, even with maxLightLevel turned off. */
    public static void blockLightLimit(GameTestHelper helper) {
        Limits limits = new Limits(15, 3, 15);
        helper.setDayTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(5), 4))
                .thenExecute(() -> check(helper, !trySleep(helper, limits).slept(),
                        "should stay awake at block light 4 with maxBlockLightLevel 3"))
                .thenWaitUntil(() -> roomIsReady(helper, Room.lit(4), 3))
                .thenExecute(() -> check(helper, trySleep(helper, limits).slept(),
                        "should fall asleep at block light 3 with maxBlockLightLevel 3"))
                .thenSucceed();
    }

    /** maxSkyLightLevel limits the moonlight that reaches a bed under the open sky. */
    public static void skyLightLimit(GameTestHelper helper) {
        helper.setDayTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    build(helper, new Room(false, 0));
                    waitForNight(helper);
                    check(helper, skyLight(helper) == 15, "waiting for the open sky to light the bed, its sky light is " + skyLight(helper));
                    // Light from outside the room, like the beacons older versions put on finished tests, is fine as
                    // long as the moonlight is brighter.
                    check(helper, light(helper) > blockLight(helper), "waiting for the moonlight to outshine block light "
                            + blockLight(helper) + " at the bed");
                })
                .thenExecute(() -> {
                    // The light level at the bed is the brighter of block light and moonlight, so it's the moonlight.
                    int moonlight = light(helper);
                    check(helper, !trySleep(helper, new Limits(15, 15, moonlight - 1)).slept(),
                            "should stay awake in moonlight " + moonlight + " with maxSkyLightLevel " + (moonlight - 1));
                    check(helper, trySleep(helper, new Limits(15, 15, moonlight)).slept(),
                            "should fall asleep in moonlight " + moonlight + " with maxSkyLightLevel " + moonlight);
                })
                .thenSucceed();
    }

    /** Limits below 0 count as 0 instead of making every bed too bright. */
    public static void outOfRangeLimitsAreClamped(GameTestHelper helper) {
        helper.setDayTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> check(helper, trySleep(helper, new Limits(-5, -5, -5)).slept(),
                        "negative limits should count as 0, so light level 0 is still dark enough"))
                .thenSucceed();
    }

    /** A dark bed doesn't overrule another mod that refuses the sleep attempt. */
    public static void otherModsCanStillRefuse(GameTestHelper helper) {
        helper.setDayTime(MIDNIGHT);
        helper.startSequence()
                .thenWaitUntil(() -> roomIsReady(helper, Room.DARK, 0))
                .thenExecute(() -> {
                    otherModRefuses = true;
                    boolean slept;
                    try {
                        slept = trySleep(helper, Limits.DEFAULT).slept();
                    } finally {
                        otherModRefuses = false;
                    }
                    check(helper, !slept, "another mod's refusal should keep the player awake in a dark bed");
                    check(helper, trySleep(helper, Limits.DEFAULT).slept(),
                            "should fall asleep once the other mod stops refusing");
                })
                .thenSucceed();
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

    private static void build(GameTestHelper helper, Room room) {
        for (int x = 0; x <= 4; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = 0; z <= 4; z++) {
                    boolean wall = x == 0 || x == 4 || z == 0 || z == 4 || y == 0 || (y == 3 && room.roof());
                    place(helper, new BlockPos(x, y, z), (wall ? Blocks.STONE : Blocks.AIR).defaultBlockState());
                }
            }
        }
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        place(helper, BED_FOOT, bed.setValue(BedBlock.PART, BedPart.FOOT));
        place(helper, BED_HEAD, bed.setValue(BedBlock.PART, BedPart.HEAD));
        place(helper, LAMP, room.lamp() == 0
                ? Blocks.AIR.defaultBlockState()
                : Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, room.lamp()));
    }

    private static void place(GameTestHelper helper, BlockPos pos, BlockState state) {
        if (!helper.getBlockState(pos).equals(state)) {
            helper.setBlock(pos, state);
        }
    }

    /** Has a fresh mock player try to sleep in the bed with the given limits, then wakes and removes them. */
    private static Attempt trySleep(GameTestHelper helper, Limits limits) {
        SleepInDarknessConfig config = SleepInDarkness.config();
        Limits saved = Limits.of(config);
        ServerPlayer player = makeMockPlayer(helper);
        try {
            limits.applyTo(config);
            BlockPos spot = helper.absolutePos(PLAYER);
            player.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
            helper.useBlock(BED_HEAD, player);
            return new Attempt(player.isSleeping(), hasLightsOut(helper, player));
        } finally {
            saved.applyTo(config);
            if (player.isSleeping()) {
                player.stopSleepInBed(true, true);
            }
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
    }

    /**
     * A mock player like {@link GameTestHelper#makeMockServerPlayerInLevel()}, but with a network channel behind its
     * connection. Forge sets up its networking for every player that joins and crashes on the channel-less connection
     * of 1.20.1's mock player. Later versions of the game give their mock players a channel like this themselves.
     */
    private static ServerPlayer makeMockPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "test-mock-player")) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return true;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player);
        return player;
    }

    private static boolean hasLightsOut(GameTestHelper helper, ServerPlayer player) {
        Advancement lightsOut = helper.getLevel().getServer().getAdvancements().getAdvancement(SleepInDarkness.id("lights_out"));
        check(helper, lightsOut != null, "the Lights Out advancement isn't loaded");
        return player.getAdvancements().getOrStartProgress(lightsOut).isDone();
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
        check(helper, helper.getLevel().isNight(), "waiting for night");
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }

    private SleepInDarknessGameTests() {
    }
}
