package dev.lolcraft.client;

import dev.lolcraft.ClientConfig;
import dev.lolcraft.LolCraft;
import dev.lolcraft.event.EffectEvents;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.joml.Vector3f;

/**
 * Клиентские анимации новых эффектов:
 * головокружение: качание камеры, а при амплитуде 1 полная бочка,
 * реактивная тяга: расширение FOV и мелкая дрожь,
 * вокруг головы кружатся звёздочки, от вонючек поднимаются зелёные клубы.
 */
@EventBusSubscriber(modid = LolCraft.MOD_ID, value = Dist.CLIENT)
public class ClientEffectEvents {
    private static final DustParticleOptions STAR = new DustParticleOptions(new Vector3f(1.0F, 0.84F, 0.18F), 0.9F);
    private static final DustParticleOptions STINK = new DustParticleOptions(new Vector3f(0.48F, 0.8F, 0.18F), 1.3F);

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        CreamState.tick(mc);
        EffectState.tick(mc);
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!ClientConfig.CAMERA.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        float partial = (float) event.getPartialTick();
        float t = mc.player.tickCount + partial;

        EffectState.Tracker dizzy = EffectState.DIZZY;
        if (dizzy.active) {
            if (dizzy.amplifier >= 1) {
                // Бочка: ровно один оборот за время эффекта, плавно со старта и до финиша.
                event.setRoll(event.getRoll() + 360.0F * smooth(dizzy.progress(partial)));
            } else {
                float k = Mth.clamp(dizzy.left(partial) / 20.0F, 0.0F, 1.0F)
                        * Mth.clamp(dizzy.elapsed(partial) / 8.0F, 0.0F, 1.0F);
                event.setRoll(event.getRoll() + Mth.sin(t * 0.18F) * 7.0F * k);
                event.setYaw(event.getYaw() + Mth.sin(t * 0.11F + 1.3F) * 4.0F * k);
                event.setPitch(event.getPitch() + Mth.cos(t * 0.14F) * 3.0F * k);
            }
        }

        EffectState.Tracker jet = EffectState.JET;
        if (jet.active && jet.remaining <= EffectEvents.thrustTicks(jet.amplifier)) {
            // Тяга включена: вибрация корпуса.
            event.setRoll(event.getRoll() + Mth.sin(t * 2.7F) * 0.7F);
            event.setPitch(event.getPitch() + Mth.sin(t * 3.3F) * 0.35F);
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        EffectState.Tracker jet = EffectState.JET;
        int thrust = EffectEvents.thrustTicks(jet.amplifier);
        if (!ClientConfig.CAMERA.get() || !jet.active || jet.remaining > thrust) {
            return;
        }
        // Плавно разгоняемся в начале тяги и сбрасываем в конце. Чем больше мисок, тем шире FOV.
        float partial = (float) event.getPartialTick();
        float in = Mth.clamp((thrust - jet.left(partial)) / 10.0F, 0.0F, 1.0F);
        float out = Mth.clamp(jet.left(partial) / 10.0F, 0.0F, 1.0F);
        event.setFOV(event.getFOV() + (6.0F + 1.5F * jet.amplifier) * Math.min(in, out));
    }

    /** Частицы вокруг любых существ с эффектами. Для себя от первого лица ничего не рисуем: мешает обзору. */
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!entity.level().isClientSide || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        boolean hasDizzy = living.hasEffect(ModEffects.DIZZY);
        boolean hasStink = living.hasEffect(ModEffects.STINKY);
        if (!hasDizzy && !hasStink) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        var level = living.level();
        var random = living.getRandom();

        if (hasDizzy && living.tickCount % 2 == 0) {
            double y = living.getY() + living.getBbHeight() + 0.2;
            double radius = 0.35 + living.getBbWidth() * 0.3;
            for (int i = 0; i < 3; i++) {
                double a = living.tickCount * 0.35 + i * (Math.PI * 2.0 / 3.0);
                level.addParticle(STAR, living.getX() + Math.cos(a) * radius, y + Math.sin(a * 2.0) * 0.05,
                        living.getZ() + Math.sin(a) * radius, 0.0, 0.0, 0.0);
            }
        }
        if (hasStink && living.tickCount % 3 == 0) {
            level.addParticle(STINK,
                    living.getX() + (random.nextDouble() - 0.5) * living.getBbWidth() * 1.4,
                    living.getY() + random.nextDouble() * living.getBbHeight(),
                    living.getZ() + (random.nextDouble() - 0.5) * living.getBbWidth() * 1.4,
                    (random.nextDouble() - 0.5) * 0.02, 0.04 + random.nextDouble() * 0.03,
                    (random.nextDouble() - 0.5) * 0.02);
        }
    }
}
