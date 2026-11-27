package dev.lolcraft;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Клиентский конфиг (config/lolcraft-client.toml): визуальные эффекты торта. */
public class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue OVERLAY = BUILDER
            .comment("Рисовать крем, ягоды и бисквит на экране, когда в тебя попали тортом")
            .define("creamOverlay", true);

    public static final ModConfigSpec.BooleanValue SHAKE = BUILDER
            .comment("Лёгкая тряска камеры в момент попадания торта")
            .define("creamShake", true);

    public static final ModConfigSpec.BooleanValue CAMERA = BUILDER
            .comment("Эффекты камеры: качание и бочка при головокружении, расширение FOV на реактивной тяге. "
                    + "Отключи, если укачивает")
            .define("cameraEffects", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
