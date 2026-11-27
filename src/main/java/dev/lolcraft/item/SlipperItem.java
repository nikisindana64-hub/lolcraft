package dev.lolcraft.item;

import dev.lolcraft.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Тапок судьбы: бьёт слабо, но отшвыривает на другой конец карты с пищащим звуком. */
public class SlipperItem extends Item {
    private static final String[] LINES = {
            "Мама бьёт — значит любит!",
            "ЭТО ТЕБЕ ЗА ВСЁ!",
            "Тапком по самолюбию!",
            "Домой. Быстро.",
            "Сколько раз тебе говорить?!"
    };

    public SlipperItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Level level = target.level();
        if (!level.isClientSide) {
            double dx = attacker.getX() - target.getX();
            double dz = attacker.getZ() - target.getZ();
            target.knockback(2.5D, dx, dz);
            target.setDeltaMovement(target.getDeltaMovement().add(0.0, 0.5, 0.0));
            target.hurtMarked = true;
            target.addEffect(new MobEffectInstance(ModEffects.DIZZY, 60, 0, false, true, true));

            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.CHICKEN_HURT, SoundSource.PLAYERS, 1.2F, 1.8F);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                        target.getX(), target.getY() + target.getBbHeight() + 0.3, target.getZ(),
                        3, 0.3, 0.1, 0.3, 0.0);
            }
            if (attacker instanceof Player player) {
                player.displayClientMessage(Component.literal(LINES[level.random.nextInt(LINES.length)]), true);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lolcraft.slipper"));
    }
}
