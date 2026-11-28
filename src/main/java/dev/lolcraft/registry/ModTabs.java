package dev.lolcraft.registry;

import dev.lolcraft.LolCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LolCraft.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lolcraft"))
                    .icon(() -> new ItemStack(ModItems.BANANA.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.BANANA.get());
                        output.accept(ModItems.BANANA_PEEL.get());
                        output.accept(ModItems.SLIPPER.get());
                        output.accept(ModItems.WHOOPEE_CUSHION.get());
                        output.accept(ModItems.CHICKEN_GRENADE.get());
                        output.accept(ModItems.RUBBER_DUCK.get());
                        output.accept(ModItems.PARTY_POPPER.get());
                        output.accept(ModItems.CREAM_PIE.get());
                        output.accept(ModItems.BEANS.get());
                        output.accept(ModItems.CLOWN_NOSE.get());
                        output.accept(ModItems.SQUIRT_FLOWER.get());
                        output.accept(ModItems.MAGIC_HAT.get());
                        output.accept(ModItems.PRANK_TNT.get());
                        output.accept(ModItems.JOKE_MERCHANT_SPAWN_EGG.get());
                    })
                    .build());
}
