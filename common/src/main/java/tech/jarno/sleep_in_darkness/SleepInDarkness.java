package tech.jarno.sleep_in_darkness;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.jarno.sleep_in_darkness.event.GameEvents;

public class SleepInDarkness {

    public static final Logger logger = LoggerFactory.getLogger(SleepInDarkness.class);

    public static final String MOD_ID = "sleep_in_darkness";

    /**
     * Beds in this block tag skip the light check. It holds the hammocks from Comforts and Sleep Tight and the coffins
     * from Vampirism by default, and data packs can add or remove entries.
     */
    public static final TagKey<Block> IGNORES_LIGHT = TagKey.create(Registries.BLOCK, id("ignores_light"));

    /**
     * Dimensions whose dimension type is in this tag skip the light check. The mod doesn't add any: data packs fill it,
     * for example with a modded dimension that never gets dark.
     */
    public static final TagKey<DimensionType> DIMENSION_IGNORES_LIGHT = TagKey.create(Registries.DIMENSION_TYPE,
            id("ignores_light"));

    /**
     * Whoever wears one of these items on their head sleeps in any light. It holds the carved pumpkin by default, and
     * data packs can add or remove entries.
     */
    public static final TagKey<Item> SLEEP_MASKS = TagKey.create(Registries.ITEM, id("sleep_masks"));

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SleepInDarknessConfig config() {
        return Balm.getConfig().getActive(SleepInDarknessConfig.class);
    }

    public static void initialize() {
        // Balm sends the options marked @Synced to each player who joins.
        Balm.getConfig().registerConfig(SleepInDarknessConfig.class);
        Balm.getEvents().onTickEvent(TickType.ServerPlayer, TickPhase.End, GameEvents::onPlayerTick);
    }
}
