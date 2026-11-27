package dev.lolcraft.client;

import dev.lolcraft.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Клиентское состояние «в меня попали тортом»: когда началось, какой вариант брызг, как он повёрнут.
 * Всё берётся из оставшейся длительности эффекта, поэтому работает на любом сервере.
 */
public final class CreamState {
    public static boolean active;
    public static int total = 1;
    public static int elapsedTicks;
    public static int variant;
    public static float tilt;
    public static boolean mirror;

    private static int lastRemaining;

    private CreamState() {
    }

    public static void tick(Minecraft mc) {
        MobEffectInstance effect = mc.player == null ? null : mc.player.getEffect(ModEffects.CREAM_FACE);
        if (effect == null) {
            active = false;
            lastRemaining = 0;
            return;
        }
        int remaining = effect.getDuration();
        if (!active || remaining > lastRemaining + 1) {
            // новое попадание: свой вариант брызг, свой наклон и своё зеркало
            active = true;
            total = Math.max(1, remaining);
            variant = mc.player.getRandom().nextInt(CreamOverlay.VARIANTS);
            tilt = (mc.player.getRandom().nextFloat() - 0.5F) * 28.0F;
            mirror = mc.player.getRandom().nextBoolean();
        }
        lastRemaining = remaining;
        elapsedTicks = Mth.clamp(total - remaining, 0, total);
    }

    public static float elapsed(float partialTick) {
        return elapsedTicks + Mth.clamp(partialTick, 0.0F, 1.0F);
    }
}
