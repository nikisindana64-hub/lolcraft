package dev.lolcraft.item;

import dev.lolcraft.util.Confetti;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Хлопушка: бабах, конфетти, ноты. Используется один раз. */
public class PartyPopperItem extends Item {
    public PartyPopperItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level instanceof ServerLevel server) {
            Vec3 pos = player.getEyePosition().add(player.getLookAngle().scale(1.5));
            Confetti.burstWithSound(server, pos.x, pos.y, pos.z);
            Vec3 look = player.getLookAngle();
            for (int i = 0; i < 3; i++) {
                Confetti.burst(server, pos.x + look.x * i, pos.y + look.y * i, pos.z + look.z * i, 6, 0.35, 0.3);
            }
            server.sendParticles(ParticleTypes.NOTE, pos.x, pos.y, pos.z, 8, 0.6, 0.4, 0.6, 1.0);
            player.displayClientMessage(Component.literal("ХЛОПУШКА! Ура!"), true);
        }

        player.getCooldowns().addCooldown(this, 10);
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lolcraft.party_popper"));
    }
}
