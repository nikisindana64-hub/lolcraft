package dev.lolcraft.event;

import dev.lolcraft.util.VillagerFx;
import dev.lolcraft.LolCraft;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;
import java.util.Random;

/** Серверная логика эффектов: реактивная тяга, шатание мобов и заразная вонь. */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class EffectEvents {
    private static final Random RANDOM = new Random();
    /** Тяга при одной миске бобов (5 с). Каждая следующая миска добавляет ещё JET_EXTRA_TICKS. */
    public static final int JET_THRUST_TICKS = 100;
    public static final int JET_EXTRA_TICKS = 60;
    public static final int JET_MAX_AMPLIFIER = 9;

    /**
     * Сколько тиков до конца эффекта длится сама тяга при данной амплитуде (амплитуда = съеденные миски - 1).
     * Всё, что дольше этого остатка, считается разгоном. Клиент использует то же правило.
     */
    public static int thrustTicks(int amplifier) {
        return JET_THRUST_TICKS + JET_EXTRA_TICKS * amplifier;
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide
                || !(living.level() instanceof ServerLevel server)) {
            return;
        }
        if (living.getActiveEffectsMap().isEmpty()) {
            return;
        }

        MobEffectInstance jet = living.getEffect(ModEffects.JET);
        if (jet != null) {
            jet(living, server, jet.getDuration(), jet.getAmplifier());
        }
        if (!(living instanceof Player) && living.hasEffect(ModEffects.DIZZY)) {
            stagger(living);
        }
        if (living.hasEffect(ModEffects.STINKY)) {
            stinky(living, server);
        }
    }

    private static void jet(LivingEntity living, ServerLevel server, int duration, int amp) {
        int thrust = thrustTicks(amp);
        if (duration > thrust) {
            // разгон: живот урчит и булькает
            if (living.tickCount % 12 == 0) {
                server.playSound(null, living.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_OUT,
                        SoundSource.NEUTRAL, 0.5F, 0.5F + RANDOM.nextFloat() * 0.2F);
                server.sendParticles(ParticleTypes.SNEEZE, living.getX(), living.getY() + living.getBbHeight() * 0.4,
                        living.getZ(), 2, 0.2, 0.1, 0.2, 0.01);
            }
            return;
        }

        if (duration == thrust) {
            // старт: бабах и облако
            server.playSound(null, living.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_UP,
                    SoundSource.NEUTRAL, 2.0F, 0.4F);
            server.sendParticles(ParticleTypes.POOF, living.getX(), living.getY() + 0.5, living.getZ(),
                    25, 0.4, 0.2, 0.4, 0.08);
        }

        // тяга: ускоряемся по взгляду, падение не вредит
        Vec3 look = living.getLookAngle();
        Vec3 dm = living.getDeltaMovement();
        // Чем больше мисок, тем сильнее тяга и выше потолок скорости: дальше летишь.
        double power = 1.0 + 0.3 * amp;
        double maxSpeed = 1.1 + 0.25 * amp;
        double nx = dm.x + look.x * 0.11 * power;
        double nz = dm.z + look.z * 0.11 * power;
        double ny = Mth.clamp(dm.y + 0.06 + look.y * 0.07 * power, -0.5, 0.8 + 0.12 * amp);
        double horizontal = Math.sqrt(nx * nx + nz * nz);
        if (horizontal > maxSpeed) {
            nx *= maxSpeed / horizontal;
            nz *= maxSpeed / horizontal;
        }
        living.setDeltaMovement(nx, ny, nz);
        living.hurtMarked = true;
        living.fallDistance = 0.0F;

        Vec3 back = living.position().add(look.scale(-0.5)).add(0.0, living.getBbHeight() * 0.45, 0.0);
        server.sendParticles(ParticleTypes.SNEEZE, back.x, back.y, back.z, 2 + amp, 0.1, 0.1, 0.1, 0.02);
        server.sendParticles(ParticleTypes.CLOUD, back.x, back.y, back.z, 1 + amp, 0.1, 0.1, 0.1, 0.01 + 0.01 * amp);
        if (living.tickCount % 3 == 0) {
            server.playSound(null, living.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_OUT,
                    SoundSource.NEUTRAL, 1.0F, 0.5F + RANDOM.nextFloat() * 0.3F);
        }
    }

    private static void stagger(LivingEntity living) {
        if (living.tickCount % 8 == 0 && living.onGround()) {
            Vec3 dm = living.getDeltaMovement();
            living.setDeltaMovement(dm.x + (RANDOM.nextDouble() - 0.5) * 0.4, 0.15, dm.z + (RANDOM.nextDouble() - 0.5) * 0.4);
            living.hurtMarked = true;
        }
    }

    /** Вонь заразна: игроки и жители в двух с половиной блоках иногда подхватывают её. */
    private static void stinky(LivingEntity living, ServerLevel server) {
        if ((living.tickCount + living.getId()) % 20 != 0) {
            return;
        }
        MobEffectInstance mine = living.getEffect(ModEffects.STINKY);
        if (mine == null || mine.getDuration() < 40) {
            return;
        }
        List<LivingEntity> near = server.getEntitiesOfClass(LivingEntity.class,
                new AABB(living.blockPosition()).inflate(2.5), e -> e != living && (e instanceof Player || e instanceof Villager));
        for (LivingEntity other : near) {
            if (!other.hasEffect(ModEffects.STINKY) && RANDOM.nextInt(5) == 0) {
                other.addEffect(new MobEffectInstance(ModEffects.STINKY, 120, 0, false, false, true));
                if (other instanceof Villager villager) {
                    VillagerFx.unhappy(villager);
                }
            }
        }
    }
}
