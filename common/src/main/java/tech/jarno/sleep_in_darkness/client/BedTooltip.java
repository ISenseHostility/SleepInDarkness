package tech.jarno.sleep_in_darkness.client;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.compatibility.hudinfo.BlockInfoContext;
import net.blay09.mods.balm.platform.compatibility.hudinfo.HudInfoOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import tech.jarno.sleep_in_darkness.SleepInDarkness;
import tech.jarno.sleep_in_darkness.SleepInDarknessTexts;
import tech.jarno.sleep_in_darkness.light.LightCheck;

/**
 * Adds a line to the Jade and WTHIT tooltips of beds, saying whether the bed is dark enough to sleep in, like
 * "Dark enough to sleep (4/7)", or by day whether it will be tonight. Balm passes it on to whichever of the two is
 * installed.
 */
public final class BedTooltip {

    public static void register() {
        Balm.modSupport().hudInfo().registerGlobalBlockInfo(SleepInDarkness.id("bed_light"), BedTooltip::append);
    }

    private static void append(BlockInfoContext context, HudInfoOutput output) {
        BlockState state = context.state();
        if (isBed(state)) {
            output.text(SleepInDarknessTexts.tooltip(LightCheck.preview(context.player(), headOf(context.pos(), state))));
        }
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
