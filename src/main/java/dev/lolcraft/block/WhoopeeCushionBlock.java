package dev.lolcraft.block;

import dev.lolcraft.util.VillagerFx;
import com.mojang.serialization.MapCodec;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Подушка-пердушка. Наступил: громкий звук, зелёное облако, все рядом в шоке,
 * жители деревни недовольно мотают головой.
 */
public class WhoopeeCushionBlock extends Block {
    public static final MapCodec<WhoopeeCushionBlock> CODEC = simpleCodec(WhoopeeCushionBlock::new);
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0);
    private static final String COOLDOWN_KEY = "lolcraft_whoopee_cd";

    private static final String[] PHRASES = {
            " сел на подушку. Звук слышали в соседней деревне.",
            " исполнил соло на воздушных инструментах.",
            " выпустил на волю дух предков.",
            " поставил рекорд громкости, всем срочно проветрить помещение.",
            " сделал это. Назад дороги нет."
    };

    public WhoopeeCushionBlock(Properties properties) {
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
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living.isCrouching()) {
            return;
        }

        CompoundTag data = entity.getPersistentData();
        long now = server.getGameTime();
        if (now - data.getLong(COOLDOWN_KEY) < 30L) {
            return;
        }
        data.putLong(COOLDOWN_KEY, now);

        float pitch = 0.4F + server.random.nextFloat() * 0.4F;
        server.playSound(null, pos, SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.BLOCKS, 2.0F, pitch);
        server.playSound(null, pos, SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.BLOCKS, 1.0F, pitch + 0.2F);
        server.sendParticles(ParticleTypes.SNEEZE,
                pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                25, 0.3, 0.2, 0.3, 0.05);

        // Тот, кто сел, воняет сильнее всех, и вонь заразна.
        living.addEffect(new MobEffectInstance(ModEffects.STINKY, 240, 0, false, false, true));

        List<LivingEntity> nearby = server.getEntitiesOfClass(LivingEntity.class,
                new AABB(pos).inflate(4.0), e -> e != living);
        for (LivingEntity other : nearby) {
            if (other instanceof Villager villager) {
                VillagerFx.unhappy(villager);
            } else if (other instanceof Player victim) {
                victim.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120));
                victim.addEffect(new MobEffectInstance(ModEffects.STINKY, 120, 0, false, false, true));
            }
        }

        if (living instanceof ServerPlayer player) {
            String phrase = PHRASES[server.random.nextInt(PHRASES.length)];
            server.getServer().getPlayerList().broadcastSystemMessage(
                    Component.empty().append(player.getDisplayName()).append(Component.literal(phrase)), false);
        }
    }
}
