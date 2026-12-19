package tech.jarno.sleep_in_darkness;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import tech.jarno.sleep_in_darkness.light.LightCheck;

import java.util.Map;

/**
 * The texts the mod shows to players. Each one carries its English text as a fallback, so a player whose game doesn't
 * have the mod's translations, like one without the mod installed, reads English instead of a translation key. The
 * fallbacks have to match en_us.json, which a GameTest checks.
 */
public final class SleepInDarknessTexts {

    public static final String TOO_BRIGHT = "notification.sleep_in_darkness.too_bright";
    public static final String HOLDING_LIGHT = "notification.sleep_in_darkness.holding_light";
    public static final String TOOLTIP_DARK_ENOUGH = "tooltip.sleep_in_darkness.dark_enough";
    public static final String TOOLTIP_TOO_BRIGHT = "tooltip.sleep_in_darkness.too_bright";
    public static final String TOOLTIP_TOO_MUCH_BLOCK_LIGHT = "tooltip.sleep_in_darkness.too_much_block_light";
    public static final String TOOLTIP_TOO_MUCH_SKY_LIGHT = "tooltip.sleep_in_darkness.too_much_sky_light";
    public static final String TOOLTIP_HOLDING_LIGHT = "tooltip.sleep_in_darkness.holding_light";
    public static final String TOOLTIP_ANY_LIGHT = "tooltip.sleep_in_darkness.any_light";

    /** The English text of every key above. */
    public static final Map<String, String> FALLBACKS = Map.of(
            TOO_BRIGHT, "It's too bright to fall asleep here",
            HOLDING_LIGHT, "Put your light away to fall asleep",
            TOOLTIP_DARK_ENOUGH, "Dark enough to sleep (%s/%s)",
            TOOLTIP_TOO_BRIGHT, "Too bright (%s/%s)",
            TOOLTIP_TOO_MUCH_BLOCK_LIGHT, "Too much block light (%s/%s)",
            TOOLTIP_TOO_MUCH_SKY_LIGHT, "Too much sky light (%s/%s)",
            TOOLTIP_HOLDING_LIGHT, "Too bright with a light in hand (%s/%s)",
            TOOLTIP_ANY_LIGHT, "Light doesn't matter here");

    /** The message a player gets when the light keeps them awake. */
    public static Component sleepProblem(LightCheck.Verdict verdict) {
        String key = verdict == LightCheck.Verdict.HOLDING_LIGHT ? HOLDING_LIGHT : TOO_BRIGHT;
        return text(key).withStyle(ChatFormatting.RED);
    }

    /** The line the Jade and WTHIT tooltips show for a bed. */
    public static Component tooltip(LightCheck.Result result) {
        return switch (result.verdict()) {
            case BED_IGNORES_LIGHT, DIMENSION_IGNORES_LIGHT -> text(TOOLTIP_ANY_LIGHT).withStyle(ChatFormatting.GRAY);
            case DARK_ENOUGH -> text(TOOLTIP_DARK_ENOUGH, result).withStyle(ChatFormatting.GREEN);
            case TOO_BRIGHT -> text(TOOLTIP_TOO_BRIGHT, result).withStyle(ChatFormatting.RED);
            case TOO_MUCH_BLOCK_LIGHT -> text(TOOLTIP_TOO_MUCH_BLOCK_LIGHT, result).withStyle(ChatFormatting.RED);
            case TOO_MUCH_SKY_LIGHT -> text(TOOLTIP_TOO_MUCH_SKY_LIGHT, result).withStyle(ChatFormatting.RED);
            case HOLDING_LIGHT -> text(TOOLTIP_HOLDING_LIGHT, result).withStyle(ChatFormatting.RED);
        };
    }

    private static MutableComponent text(String key) {
        return Component.translatableWithFallback(key, FALLBACKS.get(key));
    }

    private static MutableComponent text(String key, LightCheck.Result result) {
        return Component.translatableWithFallback(key, FALLBACKS.get(key), result.light(), result.limit());
    }

    private SleepInDarknessTexts() {
    }
}
