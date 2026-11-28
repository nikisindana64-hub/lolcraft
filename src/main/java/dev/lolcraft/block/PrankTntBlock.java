package dev.lolcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lolcraft.Config;
import dev.lolcraft.registry.ModEffects;
import dev.lolcraft.util.Confetti;
import dev.lolcraft.util.LaughTrack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Шутейная ТНТ. ПКМ или сигнал редстоуна: 2 секунды шипит и дымит, потом ничего не разрушает,
 * а устраивает один из трёх сюрпризов: салют с подбрасыванием, залп тортов или куриный взрыв.
 */
public class PrankTntBlock extends Block {
    public static final MapCodec<PrankTntBlock> CODEC = simpleCodec(PrankTntBlock::new);
    /** 0: спокойна. 1-5: горит фитиль. */
    public static final IntegerProperty FUSE = IntegerProperty.create("fuse", 0, 5);

    public PrankTntBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FUSE, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FUSE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        arm(level, pos, state);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) {
            arm(level, pos, state);
        }
    }

    private void arm(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(FUSE) != 0 || level.isClientSide) {
            return;
        }
        level.setBlock(pos, state.setValue(FUSE, 1), 3);
        level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.scheduleTick(pos, this, 8);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int fuse = state.getValue(FUSE);
        if (fuse == 0) {
            return;
        }
        double x = pos.getX() + 0.5, y = pos.getY() + 1.1, z = pos.getZ() + 0.5;
        if (fuse < 5) {
            level.setBlock(pos, state.setValue(FUSE, fuse + 1), 3);
            level.sendParticles(ParticleTypes.SMOKE, x, y, z, 6, 0.12, 0.1, 0.12, 0.02);
            level.sendParticles(ParticleTypes.FLAME, x, y, z, 2, 0.05, 0.05, 0.05, 0.01);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.0F + fuse * 0.2F);
            level.scheduleTick(pos, this, 7);
            return;
        }
        boom(level, pos);
    }

    private void boom(ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        Vec3 c = Vec3.atCenterOf(pos);
        List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(5.0));

        switch (level.random.nextInt(3)) {
            case 0 -> {
                // салют: всех рядом подбрасывает, кружится голова
                for (LivingEntity e : victims) {
                    Vec3 away = e.position().subtract(c).multiply(1.0, 0.0, 1.0);
                    away = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize().scale(0.5);
                    e.setDeltaMovement(away.x, 1.0, away.z);
                    e.hurtMarked = true;
                    e.fallDistance = 0.0F;
                    e.addEffect(new MobEffectInstance(ModEffects.DIZZY, 80, 0, false, true, true));
                }
                Confetti.burst(level, c.x, c.y + 0.5, c.z, 20, 1.2, 0.5);
            }
            case 1 -> {
                // залп тортов: всё в радиусе в креме
                int ticks = Config.CREAM_SECONDS.get() * 20;
                for (LivingEntity e : victims) {
                    e.addEffect(new MobEffectInstance(ModEffects.CREAM_FACE, ticks, 0, false, false, true));
                }
                level.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 40, 1.5, 0.8, 1.5, 0.05);
                level.playSound(null, pos, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.BLOCKS, 2.0F, 0.6F);
            }
            default -> {
                // куриный взрыв: цыплята разлетаются во все стороны
                for (int i = 0; i < 8; i++) {
                    Chicken chick = EntityType.CHICKEN.create(level);
                    if (chick == null) {
                        continue;
                    }
                    chick.moveTo(c.x, c.y + 0.3, c.z, level.random.nextFloat() * 360.0F, 0.0F);
                    chick.setBaby(true);
                    chick.setCustomName(Component.literal("Сюрприз"));
                    double a = i * (Math.PI * 2.0 / 8.0);
                    chick.setDeltaMovement(Math.cos(a) * 0.35, 0.5, Math.sin(a) * 0.35);
                    level.addFreshEntity(chick);
                }
            }
        }
        Confetti.burstWithSound(level, c.x, c.y + 0.5, c.z);
        level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 1.0F, 1.5F);
        LaughTrack.play(level, c.x, c.y, c.z);
    }
}
