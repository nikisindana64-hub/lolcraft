package dev.lolcraft.client;

import dev.lolcraft.LolCraft;
import dev.lolcraft.registry.ModEntities;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = LolCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CHICKEN_GRENADE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.CREAM_PIE.get(), CreamPieRenderer::new);
        event.<WanderingTrader>registerEntityRenderer(ModEntities.JOKE_MERCHANT.get(), JokeMerchantRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CreamPieModel.LAYER, CreamPieModel::createBodyLayer);
    }

    /** Вешаем слой с тортом на все рендереры живых существ, у которых есть голова, и на оба скина игрока. */
    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            EntityRenderer<?> renderer = event.getRenderer((EntityType) type);
            attach(renderer);
        }
        for (PlayerSkin.Model skin : event.getSkins()) {
            EntityRenderer<?> renderer = event.getSkin(skin);
            attach(renderer);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void attach(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HeadedModel) {
            living.addLayer(new CreamFaceLayer(living));
            living.addLayer(new ClownGearLayer(living));
        }
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        CreamOverlay.register(event);
        StinkOverlay.register(event);
    }
}
