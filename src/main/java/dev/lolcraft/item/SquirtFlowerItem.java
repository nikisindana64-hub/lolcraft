package dev.lolcraft.item;

import dev.lolcraft.registry.ModEffects;
import dev.lolcraft.util.LaughTrack;
import dev.lolcraft.util.VillagerFx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Цветок-брызгалка: ПКМ пускает струю воды на 5 блоков. Мокрому смывается торт с лица,
 * тушится огонь, жители обижаются, а эндермены и ифриты шипят от боли.
 */
public class SquirtFlowerItem extends Item {
    private static final double RANGE = 5.0;

    public SquirtFlowerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.getCooldowns().addCooldown(this, 12);
        if (!(level instanceof ServerLevel server)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(RANGE));
        LivingEntity hit = null;
        double best = Double.MAX_VALUE;
        List<LivingEntity> candidates = server.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0),
                e -> e != player && e.isAlive());
        for (LivingEntity e : candidates) {
            Optional<Vec3> clip = e.getBoundingBox().inflate(0.3).clip(eye, end);
            if (clip.isPresent()) {
                double d = eye.distanceToSqr(clip.get());
                if (d < best) {
                    best = d;
                    hit = e;
                }
            }
        }

        double length = hit == null ? RANGE : Math.sqrt(best);
        for (double t = 0.7; t < length; t += 0.3) {
            // count = 0: смещения трактуются как скорость, капли летят по струе
            server.sendParticles(ParticleTypes.SPLASH, eye.x + look.x * t, eye.y + look.y * t - 0.25,
                    eye.z + look.z * t, 0, look.x, look.y, look.z, 0.5);
        }
        server.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.6F, 1.8F);
        server.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PUFFER_FISH_STING, SoundSource.PLAYERS, 0.8F, 2.0F);

        if (hit != null) {
            Vec3 face = hit.getEyePosition();
            server.sendParticles(ParticleTypes.SPLASH, face.x, face.y, face.z, 25, 0.3, 0.25, 0.3, 0.1);
            hit.removeEffect(ModEffects.CREAM_FACE);
            hit.clearFire();
            hit.knockback(0.25D, -look.x, -look.z);
            if (hit instanceof EnderMan || hit instanceof Blaze) {
                hit.hurt(server.damageSources().magic(), 2.0F);
            }
            if (hit instanceof Villager villager) {
                VillagerFx.unhappy(villager);
            }
            if (hit instanceof Player victim) {
                victim.displayClientMessage(Component.literal("§bТебя обрызгали из цветка!"), true);
                LaughTrack.play(server, victim.getX(), victim.getY(), victim.getZ());
            }
        }
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lolcraft.squirt_flower"));
    }
}
