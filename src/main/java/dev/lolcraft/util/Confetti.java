package dev.lolcraft.util;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;

/** Общий салют: цветные обломки красителей разлетаются как конфетти. */
public final class Confetti {
    private static final Item[] COLORS = {
            Items.RED_DYE, Items.ORANGE_DYE, Items.YELLOW_DYE, Items.LIME_DYE,
            Items.LIGHT_BLUE_DYE, Items.MAGENTA_DYE, Items.PINK_DYE, Items.PURPLE_DYE
    };

    private Confetti() {
    }

    public static void burst(ServerLevel level, double x, double y, double z, int perColor, double spread, double speed) {
        for (Item dye : COLORS) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(dye)),
                    x, y, z, perColor, spread, spread, spread, speed);
        }
    }

    public static void burstWithSound(ServerLevel level, double x, double y, double z) {
        burst(level, x, y, z, 10, 0.5, 0.25);
        level.sendParticles(ParticleTypes.FIREWORK, x, y, z, 30, 0.4, 0.4, 0.4, 0.2);
        level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.5F, 1.0F);
        level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 1.5F, 1.0F);
    }
}
