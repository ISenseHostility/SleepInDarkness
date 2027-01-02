package tech.jarno.sleep_in_darkness.client;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.compatibility.hudinfo.BlockInfoContext;
import net.blay09.mods.balm.platform.compatibility.hudinfo.HudInfoOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.light.LightCheck;
import tech.jarno.sleep_in_darkness.light.LightSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adds a line to the Jade and WTHIT tooltips of beds, saying whether the bed is dark enough to sleep in, like
 * "Dark enough to sleep (4/7)", or by day whether it will be tonight. If a block or the sky makes it too bright, a second
 * line names it. Balm passes them on to whichever of the two is installed.
 */
public final class BedTooltip {

    public static void register() {
        Balm.modSupport().hudInfo().registerGlobalBlockInfo(SleepInDarkness.id("bed_light"), BedTooltip::append);
    }

    private static void append(BlockInfoContext context, HudInfoOutput output) {
        BlockState state = context.state();
        if (isBed(state)) {
            lines(context.player(), context.pos(), state).forEach(output::text);
        }
    }

    /** The lines for the bed at {@code pos}, which can be either half of it. None where beds don't work. */
    public static List<Component> lines(Player player, BlockPos pos, BlockState state) {
        if (!bedsWork(player.level())) {
            return List.of();
        }
        BlockPos bedPos = headOf(pos, state);
        LightCheck.Result result = LightCheck.preview(player, bedPos);
        List<Component> lines = new ArrayList<>();
        lines.add(SleepInDarknessTexts.tooltip(result));
        if (!result.canSleep()) {
            LightSource.find(player.level(), bedPos, SleepInDarkness.config())
                    .map(source -> LightSource.nameAt(player.level(), source))
                    .or(() -> nameOfSky(player.level(), bedPos, result))
                    .ifPresent(name -> lines.add(SleepInDarknessTexts.tooltipLightSource(name)));
        }
        return lines;
    }

    /** The sky, if that's what makes the bed too bright and the first line doesn't say so yet. */
    private static Optional<Component> nameOfSky(Level level, BlockPos bedPos, LightCheck.Result result) {
        return result.verdict() == LightCheck.Verdict.TOO_BRIGHT
                ? LightCheck.brightSky(level, bedPos, result, SleepInDarkness.config()).map(SleepInDarknessTexts::sky)
                : Optional.empty();
    }

    /** Whether beds are for sleeping in this dimension. In the Nether and the End they blow up instead. */
    private static boolean bedsWork(Level level) {
        // The game only tells the server about the rules for beds, so the player's side goes by the dimension.
        return level.dimension() != Level.NETHER && level.dimension() != Level.END;
    }

    private static boolean isBed(BlockState state) {
        return state.getBlock() instanceof AbstractBedBlock || state.is(BlockTags.BEDS)
                || state.is(SleepInDarkness.IGNORES_LIGHT);
    }

    /** The light is checked at the bed's head, where the game puts the sleeper, so look there from the foot too. */
    static BlockPos headOf(BlockPos pos, BlockState state) {
        if (state.hasProperty(BlockStateProperties.BED_PART) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                && state.getValue(BlockStateProperties.BED_PART) == BedPart.FOOT) {
            return pos.relative(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        }
        return pos;
    }

    private BedTooltip() {
    }
}
