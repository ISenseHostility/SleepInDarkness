package tech.jarno.sleep_in_darkness.client;

import net.blay09.mods.balm.client.BalmClientRegistrars;

public class SleepInDarknessClient {

    public static void initialize(BalmClientRegistrars registrars) {
        BedTooltip.register();
    }
}
