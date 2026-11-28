package dev.lolcraft.util;

import dev.lolcraft.Config;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Закадровый смех, как в ситкомах: после каждой нелепости зрители хохочут. */
public final class LaughTrack {
    private static int lastTick = Integer.MIN_VALUE / 2;

    private LaughTrack() {
    }

    public static void play(ServerLevel level, double x, double y, double z) {
        if (!Config.LAUGH_TRACK.get()) {
            return;
        }
        MinecraftServer server = level.getServer();
        int now = server.getTickCount();
        if (now - lastTick < 80) {
            return;   // не чаще раза в 4 секунды, иначе зрители охрипнут
        }
        lastTick = now;

        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) < 24.0 * 24.0) {
                player.displayClientMessage(Component.literal("§7§o(закадровый смех)"), true);
            }
        }
        int count = 5 + level.random.nextInt(3);
        int delay = 0;
        for (int i = 0; i < count; i++) {
            final boolean cheer = i == count - 2;
            final float pitch = 1.1F + level.random.nextFloat() * 0.6F;
            DelayedTasks.later(server, delay, () -> {
                SoundEvent sound = cheer ? SoundEvents.VILLAGER_CELEBRATE : SoundEvents.VILLAGER_YES;
                level.playSound(null, x, y, z, sound, SoundSource.NEUTRAL, 1.4F, pitch);
            });
            delay += 3 + level.random.nextInt(3);
        }
    }
}
