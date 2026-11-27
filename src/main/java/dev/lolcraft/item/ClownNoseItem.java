package dev.lolcraft.item;

import dev.lolcraft.registry.ModArmorMaterials;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Клоунский набор: красный нос и радужный парик. Надевается на голову ПКМ как шлем. */
public class ClownNoseItem extends ArmorItem {
    public ClownNoseItem(Properties properties) {
        super(ModArmorMaterials.CLOWN, ArmorItem.Type.HELMET, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lolcraft.clown_nose"));
    }
}
