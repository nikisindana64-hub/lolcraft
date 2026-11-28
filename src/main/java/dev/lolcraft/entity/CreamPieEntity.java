package dev.lolcraft.entity;

import dev.lolcraft.Config;
import dev.lolcraft.registry.ModEffects;
import dev.lolcraft.registry.ModEntities;
import dev.lolcraft.registry.ModItems;
import dev.lolcraft.util.LaughTrack;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Летящий торт. В полёте кувыркается (рисует CreamPieRenderer) и оставляет за собой крем.
 * Попал в живого: вешает эффект «Торт на лице», взрыв из крема, ягод и бисквита.
 */
public class CreamPieEntity extends ThrowableItemProjectile {
    public CreamPieEntity(EntityType<? extends CreamPieEntity> type, Level level) {
        super(type, level);
    }

    public CreamPieEntity(Level level, LivingEntity shooter) {
        super(ModEntities.CREAM_PIE.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.CREAM_PIE.get();
    }

    private static ParticleOptions crumbs(Item item) {
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item));
    }

    /** След из крема в полёте: рисуется только на клиенте. */
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            double r = 0.08;
            level().addParticle(crumbs(ModItems.CREAM_PIE.get()),
                    getX() + (random.nextDouble() - 0.5) * 0.25,
                    getY() + 0.1 + (random.nextDouble() - 0.5) * 0.25,
                    getZ() + (random.nextDouble() - 0.5) * 0.25,
                    (random.nextDouble() - 0.5) * r, -0.02, (random.nextDouble() - 0.5) * r);
            if (tickCount % 3 == 0) {
                level().addParticle(crumbs(Items.SWEET_BERRIES), getX(), getY() + 0.1, getZ(),
                        (random.nextDouble() - 0.5) * 0.1, 0.02, (random.nextDouble() - 0.5) * 0.1);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        if (result.getEntity() instanceof LivingEntity target) {
            int ticks = Config.CREAM_SECONDS.get() * 20;
            target.addEffect(new MobEffectInstance(ModEffects.CREAM_FACE, ticks, 0, false, false, true), getOwner());

            if (target instanceof net.minecraft.world.entity.player.Player) {
                LaughTrack.play(server, target.getX(), target.getY(), target.getZ());
            }
            Vec3 face = target.getEyePosition();
            server.sendParticles(crumbs(ModItems.CREAM_PIE.get()), face.x, face.y, face.z, 40, 0.3, 0.25, 0.3, 0.14);
            server.sendParticles(crumbs(Items.SWEET_BERRIES), face.x, face.y, face.z, 14, 0.3, 0.25, 0.3, 0.16);
            server.sendParticles(crumbs(Items.BREAD), face.x, face.y, face.z, 12, 0.3, 0.25, 0.3, 0.12);
            server.playSound(null, face.x, face.y, face.z, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.NEUTRAL, 1.4F, 0.7F);
            server.playSound(null, face.x, face.y, face.z, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.NEUTRAL, 1.2F, 0.6F);

            if (target instanceof Player player) {
                player.displayClientMessage(Component.literal("Тортом в лицо!"), true);
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel server) {
            Vec3 p = result.getLocation();
            server.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 12, 0.25, 0.25, 0.25, 0.06);
            server.sendParticles(crumbs(ModItems.CREAM_PIE.get()), p.x, p.y, p.z, 20, 0.25, 0.2, 0.25, 0.1);
            server.playSound(null, p.x, p.y, p.z, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.NEUTRAL, 1.0F, 0.9F);
            discard();
        }
    }
}
