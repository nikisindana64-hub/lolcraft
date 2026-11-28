package dev.lolcraft.item;

import dev.lolcraft.registry.ModItems;
import dev.lolcraft.util.Confetti;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Шляпа фокусника: ПКМ и из неё что-нибудь достаётся. Чаще всего кролик. Иногда ничего. */
public class MagicHatItem extends Item {
    public MagicHatItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.getCooldowns().addCooldown(this, 40);
        if (!(level instanceof ServerLevel server)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        Vec3 look = player.getLookAngle();
        Vec3 spot = player.position().add(look.x * 1.0, 1.6, look.z * 1.0);
        Vec3 toss = new Vec3(look.x * 0.25, 0.35, look.z * 0.25);

        server.sendParticles(ParticleTypes.POOF, spot.x, spot.y, spot.z, 25, 0.25, 0.25, 0.25, 0.05);
        Confetti.burst(server, spot.x, spot.y + 0.2, spot.z, 3, 0.3, 0.15);
        server.playSound(null, spot.x, spot.y, spot.z, SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, 1.3F);

        String message;
        switch (server.random.nextInt(7)) {
            case 0, 1 -> {
                spawn(server, EntityType.RABBIT, spot, toss, "Кролик из шляпы");
                message = "Та-дам! Кролик!";
            }
            case 2 -> {
                spawn(server, EntityType.CHICKEN, spot, toss, "Курица-фокусница");
                message = "Та-дам! Курица. Не кролик, но всё равно круто.";
            }
            case 3 -> {
                Item[] flowers = {Items.POPPY, Items.DANDELION, Items.OXEYE_DAISY, Items.CORNFLOWER, Items.ALLIUM};
                drop(server, new ItemStack(flowers[server.random.nextInt(flowers.length)], 3), spot, toss);
                message = "Букет цветов, как в лучших домах.";
            }
            case 4 -> {
                drop(server, new ItemStack(ModItems.CREAM_PIE.get(), 2), spot, toss);
                message = "Торт! Два. Кому-то сегодня не повезёт.";
            }
            case 5 -> {
                drop(server, new ItemStack(Items.CARROT, 3), spot, toss);
                message = "Морковка. Кролик, видимо, ушёл на обед.";
            }
            default -> message = "Шляпа пуста. Фокус не удался, но публика аплодирует.";
        }
        player.displayClientMessage(Component.literal(message), true);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private static <T extends Mob> void spawn(ServerLevel level, EntityType<T> type, Vec3 pos, Vec3 motion, String name) {
        T mob = type.create(level);
        if (mob == null) {
            return;
        }
        mob.moveTo(pos.x, pos.y, pos.z, level.random.nextFloat() * 360.0F, 0.0F);
        mob.setCustomName(Component.literal(name));
        mob.setDeltaMovement(motion);
        level.addFreshEntity(mob);
    }

    private static void drop(ServerLevel level, ItemStack stack, Vec3 pos, Vec3 motion) {
        ItemEntity item = new ItemEntity(level, pos.x, pos.y, pos.z, stack);
        item.setDeltaMovement(motion);
        level.addFreshEntity(item);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lolcraft.magic_hat"));
    }
}
