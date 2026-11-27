package dev.lolcraft.registry;

import dev.lolcraft.LolCraft;
import dev.lolcraft.effect.CreamFaceEffect;
import dev.lolcraft.effect.ScaleEffect;
import dev.lolcraft.effect.SimpleEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, LolCraft.MOD_ID);

    /** Торт на лице: рисуется на клиенте (слой на голове и крем на экране). */
    public static final DeferredHolder<MobEffect, CreamFaceEffect> CREAM_FACE =
            EFFECTS.register("cream_face", CreamFaceEffect::new);

    /** Головокружение. Амплитуда 0: шатает и крутятся звёзды, амплитуда 1: полный кувырок камеры (банан). */
    public static final DeferredHolder<MobEffect, SimpleEffect> DIZZY =
            EFFECTS.register("dizzy", () -> new SimpleEffect(MobEffectCategory.HARMFUL, 0xFFD52E));

    /** Вонь: зелёный экран и полосы, заразна для игроков и жителей рядом. */
    public static final DeferredHolder<MobEffect, SimpleEffect> STINKY =
            EFFECTS.register("stinky", () -> new SimpleEffect(MobEffectCategory.HARMFUL, 0x7ACB2E));

    /** Реактивная тяга: первые секунды урчит живот, потом тебя несёт вперёд по взгляду. */
    public static final DeferredHolder<MobEffect, SimpleEffect> JET =
            EFFECTS.register("jet", () -> new SimpleEffect(MobEffectCategory.NEUTRAL, 0x9BE36B));

    public static final DeferredHolder<MobEffect, ScaleEffect> SHRUNK =
            EFFECTS.register("shrunk", () -> new ScaleEffect(MobEffectCategory.NEUTRAL, 0x6FC3FF, "shrunk", -0.55D, 0.0D));

    public static final DeferredHolder<MobEffect, ScaleEffect> GIANT =
            EFFECTS.register("giant", () -> new ScaleEffect(MobEffectCategory.NEUTRAL, 0xFF8A3D, "giant", 1.0D, 0.6D));
}
