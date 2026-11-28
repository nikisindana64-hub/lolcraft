package dev.lolcraft.registry;

import dev.lolcraft.LolCraft;
import dev.lolcraft.item.BananaItem;
import dev.lolcraft.item.BeansItem;
import dev.lolcraft.item.ChickenGrenadeItem;
import dev.lolcraft.item.ClownNoseItem;
import dev.lolcraft.item.CreamPieItem;
import dev.lolcraft.item.MagicHatItem;
import dev.lolcraft.item.PartyPopperItem;
import dev.lolcraft.item.RubberDuckItem;
import dev.lolcraft.item.SlipperItem;
import dev.lolcraft.item.SquirtFlowerItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LolCraft.MOD_ID);

    // Банан: быстро съедается и даёт скорость, как у настоящей обезьяны.
    public static final DeferredItem<Item> BANANA = ITEMS.register("banana",
            () -> new BananaItem(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(3)
                    .saturationModifier(0.4F)
                    .alwaysEdible()
                    .fast()
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1), 1.0F)
                    .build())));

    // Банановая кожура: предмет-блок, на который можно наступить.
    public static final DeferredItem<Item> BANANA_PEEL = ITEMS.register("banana_peel",
            () -> new BlockItem(ModBlocks.BANANA_PEEL.get(), new Item.Properties()));

    public static final DeferredItem<Item> WHOOPEE_CUSHION = ITEMS.register("whoopee_cushion",
            () -> new BlockItem(ModBlocks.WHOOPEE_CUSHION.get(), new Item.Properties()));

    public static final DeferredItem<Item> SLIPPER = ITEMS.register("slipper",
            () -> new SlipperItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> CHICKEN_GRENADE = ITEMS.register("chicken_grenade",
            () -> new ChickenGrenadeItem(new Item.Properties().stacksTo(16)));

    // Товары продавца приколов
    public static final DeferredItem<Item> RUBBER_DUCK = ITEMS.register("rubber_duck",
            () -> new RubberDuckItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> PARTY_POPPER = ITEMS.register("party_popper",
            () -> new PartyPopperItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<Item> CREAM_PIE = ITEMS.register("cream_pie",
            () -> new CreamPieItem(new Item.Properties().stacksTo(16)));

    // Реактивные бобы и клоунский набор
    public static final DeferredItem<Item> BEANS = ITEMS.register("beans",
            () -> new BeansItem(new Item.Properties().stacksTo(16).food(new FoodProperties.Builder()
                    .nutrition(6)
                    .saturationModifier(0.6F)
                    .alwaysEdible()   // иначе на полный желудок бобы не съесть и эффекта не будет
                    .build())));

    public static final DeferredItem<Item> CLOWN_NOSE = ITEMS.register("clown_nose",
            () -> new ClownNoseItem(new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(40))));

    // Приколы версии 5
    public static final DeferredItem<Item> SQUIRT_FLOWER = ITEMS.register("squirt_flower",
            () -> new SquirtFlowerItem(new Item.Properties().durability(64)));

    public static final DeferredItem<Item> MAGIC_HAT = ITEMS.register("magic_hat",
            () -> new MagicHatItem(new Item.Properties().durability(32)));

    public static final DeferredItem<Item> PRANK_TNT = ITEMS.register("prank_tnt",
            () -> new BlockItem(ModBlocks.PRANK_TNT.get(), new Item.Properties()));

    public static final DeferredItem<Item> JOKE_MERCHANT_SPAWN_EGG = ITEMS.register("joke_merchant_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.JOKE_MERCHANT, 0xE0307A, 0xFFD52E, new Item.Properties()));
}
