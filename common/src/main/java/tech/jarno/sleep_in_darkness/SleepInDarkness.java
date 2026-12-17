package tech.jarno.sleep_in_darkness;

import net.blay09.mods.balm.api.Balm;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SleepInDarkness {

    public static final Logger logger = LoggerFactory.getLogger(SleepInDarkness.class);

    public static final String MOD_ID = "sleep_in_darkness";

    /**
     * Beds in this block tag skip the light check. It holds the hammocks from Comforts and Sleep Tight by default, and
     * data packs can add or remove entries.
     */
    public static final TagKey<Block> IGNORES_LIGHT = TagKey.create(Registries.BLOCK, id("ignores_light"));

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SleepInDarknessConfig config() {
        return Balm.getConfig().getActive(SleepInDarknessConfig.class);
    }

    public static void initialize() {
        // No sync message: the light level is only checked on the server.
        Balm.getConfig().registerConfig(SleepInDarknessConfig.class, null);
    }
}
