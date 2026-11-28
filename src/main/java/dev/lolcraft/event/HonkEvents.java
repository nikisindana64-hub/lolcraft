package dev.lolcraft.event;

import dev.lolcraft.LolCraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Событие honk_storm: все помеченные существа время от времени «хонкают» и пускают ноты. */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class HonkEvents {
    public static final String HONK_KEY = "lolcraft_honk_until";

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || !(living.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        if (now % 10L != 0L || living.getPersistentData().getLong(HONK_KEY) <= now) {
            return;
        }
        if (level.random.nextInt(3) != 0) {
            return;
        }
        float pitch = 0.6F + level.random.nextFloat() * 1.6F;
        level.playSound(null, living.getX(), living.getY(), living.getZ(),
                SoundEvents.PUFFER_FISH_STING, SoundSource.NEUTRAL, 1.0F, pitch);
        level.sendParticles(ParticleTypes.NOTE, living.getX(), living.getY() + living.getBbHeight() + 0.3,
                living.getZ(), 1, 0.2, 0.1, 0.2, 1.0);
    }
}
