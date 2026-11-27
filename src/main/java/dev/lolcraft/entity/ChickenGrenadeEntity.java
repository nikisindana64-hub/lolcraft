package dev.lolcraft.entity;

import dev.lolcraft.registry.ModEntities;
import dev.lolcraft.registry.ModItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Летящая курица-граната. При попадании: хлопок, перья и толпа возмущённых кур с именами. */
public class ChickenGrenadeEntity extends ThrowableItemProjectile {
    private static final String[] NAMES = {
            "Генерал Кудах", "Курочка Ряба", "Чикен Ниндзя", "Боевая Курица",
            "Пернатый Дэвид", "Мама, я курица", "Кудахтинатор", "Яичный барон"
    };

    public ChickenGrenadeEntity(EntityType<? extends ChickenGrenadeEntity> type, Level level) {
        super(type, level);
    }

    public ChickenGrenadeEntity(Level level, LivingEntity shooter) {
        super(ModEntities.CHICKEN_GRENADE.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.CHICKEN_GRENADE.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server)) {
            return;
        }

        Vec3 p = result.getLocation();
        RandomSource random = server.random;

        // Взрыв без разрушения блоков, только отбрасывание и лёгкий урон.
        server.explode(this, p.x, p.y, p.z, 1.2F, Level.ExplosionInteraction.NONE);
        server.sendParticles(ParticleTypes.POOF, p.x, p.y + 0.3, p.z, 40, 0.6, 0.4, 0.6, 0.1);
        server.sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.3, p.z, 20, 0.5, 0.3, 0.5, 0.15);
        server.playSound(null, p.x, p.y, p.z, SoundEvents.CHICKEN_AMBIENT, SoundSource.NEUTRAL, 2.0F, 0.5F);

        // Фонтан перьев (item-частицы) и кольцо облаков, расходящееся по земле.
        server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                p.x, p.y + 0.4, p.z, 45, 0.5, 0.5, 0.5, 0.25);
        for (int i = 0; i < 24; i++) {
            double a = i * (Math.PI * 2.0 / 24.0);
            // count = 0: смещения трактуются как вектор скорости, так получается ровное кольцо.
            server.sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.15, p.z, 0,
                    Math.cos(a), 0.0, Math.sin(a), 0.35);
        }

        for (int i = 0; i < 6; i++) {
            Chicken chicken = EntityType.CHICKEN.create(server);
            if (chicken == null) {
                continue;
            }
            chicken.moveTo(p.x, p.y + 0.2, p.z, random.nextFloat() * 360.0F, 0.0F);
            chicken.setDeltaMovement(
                    (random.nextDouble() - 0.5) * 1.2,
                    0.4 + random.nextDouble() * 0.4,
                    (random.nextDouble() - 0.5) * 1.2);
            chicken.eggTime = 20 + random.nextInt(40);
            chicken.setCustomName(Component.literal(NAMES[random.nextInt(NAMES.length)]));
            if (random.nextInt(3) == 0) {
                chicken.setBaby(true);
            }
            server.addFreshEntity(chicken);
        }

        if (getOwner() instanceof Player player) {
            player.displayClientMessage(Component.literal("КУДАХ-ТАХ-ТАХ!"), true);
        }

        discard();
    }
}
