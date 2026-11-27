package dev.lolcraft.item;

import dev.lolcraft.registry.ModBlocks;
import dev.lolcraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Банан: съел и получил кожуру. А если присесть и ткнуть в блок, банан превратится в готовую
 * ловушку: кожура ляжет на землю рядом.
 */
public class BananaItem extends Item {
    public BananaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;   // без приседа: обычное поедание
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedFace() == Direction.UP
                ? context.getClickedPos().above()
                : context.getClickedPos().relative(context.getClickedFace());
        BlockState peel = ModBlocks.BANANA_PEEL.get().defaultBlockState();
        if (!level.getBlockState(pos).canBeReplaced() || !peel.canSurvive(level, pos)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, peel, 3);
            level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.3F);
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack peel = new ItemStack(ModItems.BANANA_PEEL.get());
            if (!player.getInventory().add(peel)) {
                player.drop(peel, false);
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lolcraft.banana"));
        tooltip.add(Component.translatable("tooltip.lolcraft.banana_trap"));
    }
}
