package dev.lolcraft.item;

import dev.lolcraft.registry.ModEffects;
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
 * Миска бобов. Съел: 7 секунд живот урчит (разгон), потом 5 секунд реактивной тяги по взгляду.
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
            entity.addEffect(new MobEffectInstance(ModEffects.JET, 240, 0, false, false, true));
            if (entity instanceof Player player) {
                player.displayClientMessage(Component.literal("В животе зловеще булькает..."), true);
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
