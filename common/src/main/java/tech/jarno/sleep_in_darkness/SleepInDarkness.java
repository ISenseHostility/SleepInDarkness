package tech.jarno.sleep_in_darkness;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SleepInDarkness {

    public static final Logger logger = LoggerFactory.getLogger(SleepInDarkness.class);

    public static final String MOD_ID = "sleep_in_darkness";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SleepInDarknessConfig config() {
        return Balm.config().getActiveConfig(SleepInDarknessConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.config().registerConfig(SleepInDarknessConfig.class);
    }
}
