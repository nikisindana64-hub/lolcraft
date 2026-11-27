package dev.lolcraft.event;

import dev.lolcraft.LolCraft;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Торт на лице можно смыть: зайди в воду или постой под дождём. Молоко тоже снимает эффект. */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class CreamEvents {
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide) {
            return;
        }
        if ((living.tickCount + living.getId()) % 10 != 0) {
            return;
        }
        if (!living.hasEffect(ModEffects.CREAM_FACE) || !living.isInWaterOrRain()) {
            return;
        }
        living.removeEffect(ModEffects.CREAM_FACE);
        if (living.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SPLASH, living.getX(), living.getEyeY(), living.getZ(),
                    25, 0.3, 0.2, 0.3, 0.1);
            server.playSound(null, living.blockPosition(), SoundEvents.PLAYER_SPLASH, SoundSource.NEUTRAL, 0.6F, 1.4F);
        }
        if (living instanceof Player player) {
            player.displayClientMessage(Component.literal("Ты умылся. Кремом больше не пахнет."), true);
        }
    }
}
