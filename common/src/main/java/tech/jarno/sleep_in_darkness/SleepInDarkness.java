package tech.jarno.sleep_in_darkness;

import net.blay09.mods.balm.api.Balm;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SleepInDarkness {

    public static final Logger logger = LoggerFactory.getLogger(SleepInDarkness.class);

    public static final String MOD_ID = "sleep_in_darkness";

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
