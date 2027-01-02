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
    public static final String TOO_BRIGHT_UNTIL_DARK = "notification.sleep_in_darkness.too_bright_until_dark";
    public static final String HOLDING_LIGHT = "notification.sleep_in_darkness.holding_light";
    public static final String WOKEN_UP = "notification.sleep_in_darkness.woken_up";
    public static final String LIGHT_SOURCE = "notification.sleep_in_darkness.light_source";
    public static final String LIGHT_SOURCES = "notification.sleep_in_darkness.light_sources";
    public static final String SKY = "notification.sleep_in_darkness.light_source.sky";
    public static final String MOON = "notification.sleep_in_darkness.light_source.moon";
    public static final String FULL_MOON = "notification.sleep_in_darkness.light_source.full_moon";
    public static final String SKIPPING_DAY = "notification.sleep_in_darkness.skipping_day";
    public static final String TOOLTIP_DARK_ENOUGH = "tooltip.sleep_in_darkness.dark_enough";
    public static final String TOOLTIP_DARK_ENOUGH_AT_NIGHT = "tooltip.sleep_in_darkness.dark_enough_at_night";
    public static final String TOOLTIP_TOO_BRIGHT = "tooltip.sleep_in_darkness.too_bright";
    public static final String TOOLTIP_FULL_MOON = "tooltip.sleep_in_darkness.too_bright_full_moon";
    public static final String TOOLTIP_MOONLIGHT = "tooltip.sleep_in_darkness.too_bright_moonlight";
    public static final String TOOLTIP_TOO_MUCH_BLOCK_LIGHT = "tooltip.sleep_in_darkness.too_much_block_light";
    public static final String TOOLTIP_TOO_MUCH_SKY_LIGHT = "tooltip.sleep_in_darkness.too_much_sky_light";
    public static final String TOOLTIP_HOLDING_LIGHT = "tooltip.sleep_in_darkness.holding_light";
    public static final String TOOLTIP_SLEEP_MASK = "tooltip.sleep_in_darkness.sleep_mask";
    public static final String TOOLTIP_ANY_LIGHT = "tooltip.sleep_in_darkness.any_light";
    public static final String TOOLTIP_LIGHT_SOURCE = "tooltip.sleep_in_darkness.light_source";

    /** The English text of every key above. */
    public static final Map<String, String> FALLBACKS = Map.ofEntries(
            Map.entry(TOO_BRIGHT, "It's too bright to fall asleep here"),
            Map.entry(TOO_BRIGHT_UNTIL_DARK, "It's too bright to fall asleep here until it gets dark"),
            Map.entry(HOLDING_LIGHT, "Put your light away to fall asleep"),
            Map.entry(WOKEN_UP, "The light woke you up"),
            Map.entry(LIGHT_SOURCE, "%s. Light source: %s"),
            Map.entry(LIGHT_SOURCES, "%s. Light source: %s, and %s more"),
            Map.entry(SKY, "Sky"),
            Map.entry(MOON, "Moon"),
            Map.entry(FULL_MOON, "Full moon"),
            Map.entry(SKIPPING_DAY, "Sleeping through this day"),
            Map.entry(TOOLTIP_DARK_ENOUGH, "Dark enough to sleep (%s/%s)"),
            Map.entry(TOOLTIP_DARK_ENOUGH_AT_NIGHT, "Dark enough at night (%s/%s)"),
            Map.entry(TOOLTIP_TOO_BRIGHT, "Too bright (%s/%s)"),
            Map.entry(TOOLTIP_FULL_MOON, "Too bright under a full moon (%s/%s)"),
            Map.entry(TOOLTIP_MOONLIGHT, "Too bright in the moonlight (%s/%s)"),
            Map.entry(TOOLTIP_TOO_MUCH_BLOCK_LIGHT, "Too much block light (%s/%s)"),
            Map.entry(TOOLTIP_TOO_MUCH_SKY_LIGHT, "Too much sky light (%s/%s)"),
            Map.entry(TOOLTIP_HOLDING_LIGHT, "Too bright with a light in hand (%s/%s)"),
            Map.entry(TOOLTIP_SLEEP_MASK, "Your sleep mask keeps the light out"),
            Map.entry(TOOLTIP_ANY_LIGHT, "Light doesn't matter here"),
            Map.entry(TOOLTIP_LIGHT_SOURCE, "Light source: %s"));

    /** The message a player gets when the light keeps them awake. */
    public static Component sleepProblem(LightCheck.Result result, SleepInDarknessConfig config) {
        String key = switch (result.verdict()) {
            case HOLDING_LIGHT -> HOLDING_LIGHT;
            case DARK_ENOUGH_AT_NIGHT -> TOO_BRIGHT_UNTIL_DARK;
            default -> TOO_BRIGHT;
        };
        return message(key, result, config);
    }

    /** The message a player gets when the light wakes them up. */
    public static Component wokenUp(LightCheck.Result result, SleepInDarknessConfig config) {
        return message(WOKEN_UP, result, config);
    }

    /**
     * One of the messages above, followed by the name of what the light comes from, and how many others there are that
     * are too bright as well.
     */
    public static Component withLightSource(Component message, Component source, int others) {
        MutableComponent text = others == 0
                ? Component.translatableWithFallback(LIGHT_SOURCE, FALLBACKS.get(LIGHT_SOURCE), message, source)
                : Component.translatableWithFallback(LIGHT_SOURCES, FALLBACKS.get(LIGHT_SOURCES), message, source, others);
        return text.withStyle(ChatFormatting.RED);
    }

    /** The name of a light source that isn't a block, for the messages and the bed tooltip. */
    public static Component sky(LightCheck.Sky sky) {
        return text(switch (sky) {
            case SKY -> SKY;
            case MOON -> MOON;
            case FULL_MOON -> FULL_MOON;
        });
    }

    /** What the game shows everyone on a server once enough players are asleep, for sleeping by day. */
    public static Component skippingDay() {
        return text(SKIPPING_DAY);
    }

    /** A message in red, with the light level and the limit behind it, like " (11/7)", if the config asks for them. */
    private static Component message(String key, LightCheck.Result result, SleepInDarknessConfig config) {
        MutableComponent message = text(key);
        if (config.showLightLevelInMessage) {
            message.append(" (" + result.light() + "/" + result.limit() + ")");
        }
        return message.withStyle(ChatFormatting.RED);
    }

    /** The line the Jade and WTHIT tooltips show for a bed. */
    public static Component tooltip(LightCheck.Result result) {
        return switch (result.verdict()) {
            case BED_IGNORES_LIGHT, DIMENSION_IGNORES_LIGHT -> text(TOOLTIP_ANY_LIGHT).withStyle(ChatFormatting.GRAY);
            case DARK_ENOUGH -> text(TOOLTIP_DARK_ENOUGH, result).withStyle(ChatFormatting.GREEN);
            case DARK_ENOUGH_AT_NIGHT -> text(TOOLTIP_DARK_ENOUGH_AT_NIGHT, result).withStyle(ChatFormatting.GREEN);
            case WEARING_SLEEP_MASK -> text(TOOLTIP_SLEEP_MASK).withStyle(ChatFormatting.GREEN);
            case TOO_BRIGHT -> text(TOOLTIP_TOO_BRIGHT, result).withStyle(ChatFormatting.RED);
            case TOO_BRIGHT_UNDER_FULL_MOON -> text(TOOLTIP_FULL_MOON, result).withStyle(ChatFormatting.RED);
            case TOO_BRIGHT_IN_MOONLIGHT -> text(TOOLTIP_MOONLIGHT, result).withStyle(ChatFormatting.RED);
            case TOO_MUCH_BLOCK_LIGHT -> text(TOOLTIP_TOO_MUCH_BLOCK_LIGHT, result).withStyle(ChatFormatting.RED);
            case TOO_MUCH_SKY_LIGHT -> text(TOOLTIP_TOO_MUCH_SKY_LIGHT, result).withStyle(ChatFormatting.RED);
            case HOLDING_LIGHT -> text(TOOLTIP_HOLDING_LIGHT, result).withStyle(ChatFormatting.RED);
        };
    }

    /** The line below it that names what the light comes from. */
    public static Component tooltipLightSource(Component source) {
        return Component.translatableWithFallback(TOOLTIP_LIGHT_SOURCE, FALLBACKS.get(TOOLTIP_LIGHT_SOURCE), source)
                .withStyle(ChatFormatting.GRAY);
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
