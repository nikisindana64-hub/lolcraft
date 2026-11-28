package dev.lolcraft;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Общий конфиг (config/lolcraft-common.toml): частота случайных событий. */
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue RANDOM_EVENTS = BUILDER
            .comment("Включить случайные события (куриный дождь, икота, продавец приколов и т.д.)")
            .define("randomEvents", true);

    public static final ModConfigSpec.IntValue MIN_MINUTES = BUILDER
            .comment("Минимальная пауза между событиями, в минутах")
            .defineInRange("minMinutes", 4, 1, 1440);

    public static final ModConfigSpec.IntValue MAX_MINUTES = BUILDER
            .comment("Максимальная пауза между событиями, в минутах")
            .defineInRange("maxMinutes", 12, 1, 1440);

    public static final ModConfigSpec.IntValue CREAM_SECONDS = BUILDER
            .comment("Сколько секунд торт держится на лице после попадания")
            .defineInRange("creamPieSeconds", 8, 2, 60);

    public static final ModConfigSpec.BooleanValue LAUGH_TRACK = BUILDER
            .comment("Закадровый смех после падений, смертей, бананов и тортов")
            .define("laughTrack", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
