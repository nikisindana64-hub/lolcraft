package dev.lolcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.lolcraft.LolCraft;
import dev.lolcraft.entity.CreamPieEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Торт летит по траектории и кувыркается через сторону, как блин на сковородке. */
public class CreamPieRenderer extends EntityRenderer<CreamPieEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "textures/entity/cream_pie.png");

    private final CreamPieModel model;

    public CreamPieRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new CreamPieModel(context.bakeLayer(CreamPieModel.LAYER));
    }

    @Override
    public void render(CreamPieEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() / 2.0D, 0.0D);

        // нос вдоль траектории, потом кувырок вокруг боковой оси
        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));

        float t = entity.tickCount + partialTick;
        poseStack.mulPose(Axis.XP.rotationDegrees(t * 34.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.6F) * 9.0F));

        poseStack.scale(-0.55F, -0.55F, 0.55F);

        VertexConsumer consumer = buffer.getBuffer(model.renderType(TEXTURE));
        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(CreamPieEntity entity) {
        return TEXTURE;
    }
}
