package dev.lolcraft.event;

import dev.lolcraft.LolCraft;
import dev.lolcraft.item.ClownNoseItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Эффекты клоунского набора: пока нос на лице, жители деревни любят владельца,
 * а каждый прыжок сопровождается «хонком».
 */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class GearEvents {

    private static boolean wearsNose(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ClownNoseItem;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 40 != 0 || !wearsNose(player)) {
            return;
        }
        // Короткий эффект, который обновляется каждые 2 секунды: снимешь нос и скидки пропадут.
        player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 100, 0, true, false, false));
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel server) || !wearsNose(entity)) {
            return;
        }
        float pitch = 1.6F + server.random.nextFloat() * 0.5F;
        server.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.PUFFER_FISH_STING, SoundSource.PLAYERS, 1.0F, pitch);
        server.sendParticles(ParticleTypes.NOTE, entity.getX(), entity.getY() + entity.getBbHeight() + 0.2,
                entity.getZ(), 1, 0.2, 0.1, 0.2, 1.0);
    }
}
