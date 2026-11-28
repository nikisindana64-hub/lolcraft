package dev.lolcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lolcraft.util.LaughTrack;
import net.minecraft.server.level.ServerLevel;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Банановая кожура. Наступил, то есть зашёл в блок, и полетел вперёд с диким криком козла.
 * Чтобы пройти спокойно, нужно красться.
 */
public class BananaPeelBlock extends Block {
    public static final MapCodec<BananaPeelBlock> CODEC = simpleCodec(BananaPeelBlock::new);
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 1.5, 15.0);

    private static final String[] MESSAGES = {
            "Ты поскользнулся на банане! 🍌",
            "Классика жанра. Банан победил.",
            "Гравитация передаёт привет.",
            "Ты хотел просто пройти, а получилось эффектно.",
            "Кто-то бросил кожуру, и этим кем-то был не ты.",
            "Физика: 1, твоё достоинство: 0."
    };

    public BananaPeelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living.isCrouching() || !living.onGround()) {
            return;
        }

        Vec3 motion = living.getDeltaMovement();
        Vec3 dir = new Vec3(motion.x, 0.0, motion.z);
        if (dir.lengthSqr() < 1.0E-4) {
            Vec3 look = living.getLookAngle();
            dir = new Vec3(look.x, 0.0, look.z);
        }
        if (dir.lengthSqr() < 1.0E-4) {
            dir = new Vec3(1.0, 0.0, 0.0);
        }
        dir = dir.normalize().scale(1.7);

        living.setDeltaMovement(dir.x, 0.6, dir.z);
        living.hurtMarked = true;
        // Амплитуда 1: на клиенте это полный переворот камеры (бочка).
        living.addEffect(new MobEffectInstance(ModEffects.DIZZY, 36, 1, false, false, true));

        level.playSound(null, pos, SoundEvents.SLIME_BLOCK_FALL, SoundSource.BLOCKS, 1.0F, 1.4F);
        level.playSound(null, pos, SoundEvents.GOAT_SCREAMING_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.2F);

        if (level instanceof ServerLevel serverLevel) {
            LaughTrack.play(serverLevel, living.getX(), living.getY(), living.getZ());
        }
        if (living instanceof Player player) {
            String msg = MESSAGES[level.random.nextInt(MESSAGES.length)];
            player.displayClientMessage(Component.literal(msg), true);
        }

        // Иногда кожура рвётся: слишком быстро скользкая жизнь заканчивается.
        if (level.random.nextInt(4) == 0) {
            level.destroyBlock(pos, false);
        }
    }
}
