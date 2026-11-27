package dev.lolcraft.registry;

import dev.lolcraft.LolCraft;
import dev.lolcraft.entity.ChickenGrenadeEntity;
import dev.lolcraft.entity.CreamPieEntity;
import dev.lolcraft.entity.JokeMerchantEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, LolCraft.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ChickenGrenadeEntity>> CHICKEN_GRENADE =
            ENTITIES.register("chicken_grenade", () -> EntityType.Builder
                    .<ChickenGrenadeEntity>of(ChickenGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("chicken_grenade"));

    public static final DeferredHolder<EntityType<?>, EntityType<CreamPieEntity>> CREAM_PIE =
            ENTITIES.register("cream_pie", () -> EntityType.Builder
                    .<CreamPieEntity>of(CreamPieEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("cream_pie"));

    public static final DeferredHolder<EntityType<?>, EntityType<JokeMerchantEntity>> JOKE_MERCHANT =
            ENTITIES.register("joke_merchant", () -> EntityType.Builder
                    .<JokeMerchantEntity>of(JokeMerchantEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build("joke_merchant"));
}
