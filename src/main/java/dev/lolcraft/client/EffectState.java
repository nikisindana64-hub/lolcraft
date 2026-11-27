package dev.lolcraft.client;

import dev.lolcraft.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Клиентские «таймеры» эффектов локального игрока: когда начался, сколько длился, какая амплитуда.
 * Всё берётся из оставшейся длительности, поэтому работает на любом сервере без пакетов.
 */
public final class EffectState {
    public static final Tracker DIZZY = new Tracker();
    public static final Tracker STINK = new Tracker();
    public static final Tracker JET = new Tracker();

    private EffectState() {
    }

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        DIZZY.update(player == null ? null : player.getEffect(ModEffects.DIZZY));
        STINK.update(player == null ? null : player.getEffect(ModEffects.STINKY));
        JET.update(player == null ? null : player.getEffect(ModEffects.JET));
    }

    public static final class Tracker {
        public boolean active;
        public int total = 1;
        public int remaining;
        public int amplifier;
        /** Максимум длительности за текущую серию: если эффект продлили, итог растёт. */
        private int last;

        void update(MobEffectInstance effect) {
            if (effect == null) {
                active = false;
                remaining = 0;
                last = 0;
                return;
            }
            int duration = effect.getDuration();
            if (!active || duration > last + 1) {
                // новое наложение: отсчёт идёт заново
                total = Math.max(1, duration);
                active = true;
            }
            amplifier = effect.getAmplifier();
            remaining = duration;
            last = duration;
        }

        /** Прошло тиков с начала (с долями). */
        public float elapsed(float partial) {
            return Mth.clamp(total - remaining + Mth.clamp(partial, 0.0F, 1.0F), 0.0F, total);
        }

        /** 0..1: доля пройденной длительности. */
        public float progress(float partial) {
            return Mth.clamp(elapsed(partial) / Math.max(1.0F, total), 0.0F, 1.0F);
        }

        /** Остаток в тиках с долями. */
        public float left(float partial) {
            return Math.max(0.0F, remaining - Mth.clamp(partial, 0.0F, 1.0F));
        }
    }
}
