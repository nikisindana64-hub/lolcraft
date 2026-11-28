package dev.lolcraft.client;

import dev.lolcraft.LolCraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.WanderingTrader;

/**
 * Тот же рендер, что у странствующего торговца, но со своим клоунским скином
 * и 3D-реквизитом: цилиндр с цветком, парик, бабочка, ботинки и жонглирование (MerchantGearLayer).
 */
public class JokeMerchantRenderer extends WanderingTraderRenderer {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "textures/entity/joke_merchant.png");

    public JokeMerchantRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new MerchantGearLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(WanderingTrader entity) {
        return TEXTURE;
    }
}
