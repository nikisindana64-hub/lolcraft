package dev.lolcraft.entity;

import dev.lolcraft.registry.ModItems;
import dev.lolcraft.util.Confetti;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

/**
 * Продавец приколов: странствующий торговец со своим ассортиментом.
 * Платить нужно изумрудами. Бананы он ещё и скупает.
 */
public class JokeMerchantEntity extends WanderingTrader {
    private static final String[] PITCHES = {
            "Эй, красавчик! Кожура почти новая, всего один хозяин!",
            "Тапок работает безотказно. Проверено на трёх поколениях.",
            "Бананы свежие, кожура — отдельно. Это не баг, это сервис.",
            "Только сегодня: подушка-пердушка по цене подушки-пердушки!",
            "Курица-граната: взрывается, кудахчет, возвращает веру в людей.",
            "Торт в лицо? Конечно в лицо, куда же ещё."
    };

    public JokeMerchantEntity(EntityType<? extends JokeMerchantEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void updateTrades() {
        MerchantOffers offers = this.getOffers();
        offers.add(buy(1, new ItemStack(ModItems.BANANA.get(), 3), 16, 2));
        offers.add(buy(1, new ItemStack(ModItems.BANANA_PEEL.get(), 2), 16, 2));
        offers.add(buy(2, new ItemStack(ModItems.RUBBER_DUCK.get(), 1), 8, 4));
        offers.add(buy(2, new ItemStack(ModItems.PARTY_POPPER.get(), 3), 12, 3));
        offers.add(buy(3, new ItemStack(ModItems.CREAM_PIE.get(), 4), 12, 4));
        offers.add(buy(3, new ItemStack(ModItems.BEANS.get(), 2), 8, 4));
        offers.add(buy(5, new ItemStack(ModItems.CLOWN_NOSE.get(), 1), 4, 6));
        offers.add(buy(3, new ItemStack(ModItems.SQUIRT_FLOWER.get(), 1), 8, 4));
        offers.add(buy(6, new ItemStack(ModItems.MAGIC_HAT.get(), 1), 4, 6));
        offers.add(buy(7, new ItemStack(ModItems.PRANK_TNT.get(), 1), 4, 8));
        offers.add(buy(4, new ItemStack(ModItems.WHOOPEE_CUSHION.get(), 1), 6, 5));
        offers.add(buy(6, new ItemStack(ModItems.SLIPPER.get(), 1), 4, 8));
        offers.add(buy(8, new ItemStack(ModItems.CHICKEN_GRENADE.get(), 1), 4, 10));

        // Он же скупает бананы и яйца. Яйца у него ценнее золота.
        offers.add(new MerchantOffer(new ItemCost(ModItems.BANANA.get(), 8),
                new ItemStack(Items.EMERALD, 1), 8, 3, 0.05F));
        offers.add(new MerchantOffer(new ItemCost(Items.EGG, 12),
                new ItemStack(Items.EMERALD, 1), 8, 3, 0.05F));
    }

    private static MerchantOffer buy(int emeralds, ItemStack result, int maxUses, int xp) {
        return new MerchantOffer(new ItemCost(Items.EMERALD, emeralds), result, maxUses, xp, 0.05F);
    }

    /** Вместо блеяния жителя: «хонк» уточки, а в разговоре обычный торговый звук. */
    @Override
    protected SoundEvent getAmbientSound() {
        return isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.PUFFER_FISH_STING;
    }

    /** Каждая сделка заканчивается салютом. */
    @Override
    public void notifyTrade(MerchantOffer offer) {
        super.notifyTrade(offer);
        if (level() instanceof ServerLevel server) {
            Confetti.burstWithSound(server, getX(), getY() + 1.9, getZ());
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && !level().isClientSide && !isTrading()) {
            String line = PITCHES[random.nextInt(PITCHES.length)];
            player.sendSystemMessage(Component.literal("§6[Продавец приколов] §f" + line));
        }
        return super.mobInteract(player, hand);
    }
}
