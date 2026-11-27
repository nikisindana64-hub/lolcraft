package dev.lolcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.lolcraft.LolCraft;
import dev.lolcraft.item.ClownNoseItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * Клоунский набор на голове: красный нос-шарик, который смешно пульсирует,
 * и радужный парик, который покачивается. Размеры берутся от головы модели.
 * Текстура 32x16: слева нос (красный шар с бликом), справа полосы парика.
 */
public class ClownGearLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "textures/entity/clown_gear.png");
    private static final int WHITE = 0xFFFFFFFF;

    public ClownGearLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !(entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ClownNoseItem)
                || !(getParentModel() instanceof HeadedModel headed)) {
            return;
        }
        ModelPart head = headed.getHead();
        float[] b = HeadGeometry.bounds(head);
        if (b == null) {
            return;
        }
        float w = b[3] - b[0];
        float h = b[4] - b[1];
        float d = b[5] - b[2];
        float cx = (b[0] + b[3]) / 2.0F;

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        poseStack.pushPose();
        head.translateAndRotate(poseStack);
        PoseStack.Pose pose;

        // Парик: шапка сверху + занавес по бокам и сзади. Качается вокруг макушки.
        poseStack.pushPose();
        poseStack.translate(cx / 16.0F, b[1] / 16.0F, (b[2] + d * 0.5F) / 16.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(ageInTicks * 0.15F) * 3.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(ageInTicks * 0.11F + 1.0F) * 2.0F));
        poseStack.translate(-cx / 16.0F, -b[1] / 16.0F, -(b[2] + d * 0.5F) / 16.0F);
        pose = poseStack.last();
        // шапка: чёлка над лбом
        HeadGeometry.box(pose, vc, packedLight, WHITE,
                b[0] - 1.4F, b[1] - 2.6F, b[2] - 1.0F, b[3] + 1.4F, b[1] + h * 0.22F, b[5] + 1.4F,
                0.5F, 1.0F, 0.5F, 1.0F, true);
        // занавес: боковые и задние пряди до уровня глаз/ушей
        HeadGeometry.box(pose, vc, packedLight, WHITE,
                b[0] - 1.4F, b[1] + h * 0.1F, b[2] + d * 0.45F, b[3] + 1.4F, b[1] + h * 0.8F, b[5] + 1.4F,
                0.5F, 1.0F, 0.5F, 1.0F, true);
        poseStack.popPose();

        // Нос: на лице по центру чуть ниже середины. Пульсирует, как будто его сжимают.
        float s = Math.max(1.6F, w * 0.3F);
        float pulse = 1.0F + 0.1F * Mth.sin(ageInTicks * 0.5F) + 0.08F * Mth.sin(ageInTicks * 1.7F);
        float ny = b[1] + h * 0.6F;
        float nz = b[2] - s * 0.35F;
        poseStack.pushPose();
        poseStack.translate(cx / 16.0F, ny / 16.0F, nz / 16.0F);
        poseStack.scale(pulse, pulse, pulse);
        poseStack.translate(-cx / 16.0F, -ny / 16.0F, -nz / 16.0F);
        pose = poseStack.last();
        HeadGeometry.box(pose, vc, packedLight, WHITE,
                cx - s / 2.0F, ny - s / 2.0F, nz - s / 2.0F, cx + s / 2.0F, ny + s / 2.0F, nz + s / 2.0F,
                0.0F, 0.5F, 0.0F, 0.5F, true);
        poseStack.popPose();

        poseStack.popPose();
    }
}
