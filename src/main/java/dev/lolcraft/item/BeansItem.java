package dev.lolcraft.item;

import dev.lolcraft.event.EffectEvents;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Миска бобов. Съел: 2 секунды живот урчит (разгон), потом 5 секунд реактивной тяги по взгляду.
 * Чем больше мисок съедено подряд, тем сильнее тяга, выше скорость и дольше полёт (до 10 мисок).
 * Бобы можно есть даже на полный желудок (alwaysEdible).
 * Пустая миска возвращается, как у супов.
 */
public class BeansItem extends Item {
    public BeansItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            // Бобы накапливаются: каждая следующая миска, пока эффект идёт, усиливает тягу и добавляет время.
            MobEffectInstance current = entity.getEffect(ModEffects.JET);
            int bowls = 1;
            if (current == null) {
                entity.addEffect(new MobEffectInstance(ModEffects.JET, EffectEvents.thrustTicks(0) + 40, 0, false, false, true));
            } else {
                int amp = Math.min(current.getAmplifier() + 1, EffectEvents.JET_MAX_AMPLIFIER);
                bowls = amp + 1;
                entity.addEffect(new MobEffectInstance(ModEffects.JET,
                        current.getDuration() + EffectEvents.JET_EXTRA_TICKS, amp, false, false, true));
            }
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.2F, 0.6F);
            if (entity instanceof Player player) {
                player.displayClientMessage(Component.literal(bowls == 1
                        ? "В животе зловеще булькает... держись!"
                        : "Мисок съедено: " + bowls + ". Лететь будешь далеко."), true);
            }
        }
        if (entity instanceof Player player && player.hasInfiniteMaterials()) {
            return result;
        }
        ItemStack bowl = new ItemStack(Items.BOWL);
        if (result.isEmpty()) {
            return bowl;
        }
        if (entity instanceof Player player && !player.getInventory().add(bowl)) {
            player.drop(bowl, false);
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lolcraft.beans"));
    }
}
