package dev.lolcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.lolcraft.LolCraft;
import dev.lolcraft.entity.CreamPieEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Модель торта: жестяная форма, бисквит, крем, шапка из крема и три ягоды сверху.
 * Раскладка UV (64x64) должна совпадать с генератором текстуры cream_pie.png.
 */
public class CreamPieModel extends EntityModel<CreamPieEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "cream_pie"), "main");

    private final ModelPart root;

    public CreamPieModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        p.addOrReplaceChild("tin", CubeListBuilder.create().texOffs(0, 0).addBox(-5f, -1f, -5f, 10f, 2f, 10f), PartPose.ZERO);
        p.addOrReplaceChild("sponge", CubeListBuilder.create().texOffs(0, 12).addBox(-4.5f, -3f, -4.5f, 9f, 2f, 9f), PartPose.ZERO);
        p.addOrReplaceChild("cream", CubeListBuilder.create().texOffs(0, 23).addBox(-4.5f, -5f, -4.5f, 9f, 2f, 9f), PartPose.ZERO);
        p.addOrReplaceChild("dome", CubeListBuilder.create().texOffs(0, 34).addBox(-3f, -7f, -3f, 6f, 2f, 6f), PartPose.ZERO);
        p.addOrReplaceChild("strawberry", CubeListBuilder.create().texOffs(0, 42).addBox(-1f, -10f, -1f, 3f, 3f, 3f), PartPose.ZERO);
        p.addOrReplaceChild("blue1", CubeListBuilder.create().texOffs(0, 48).addBox(2f, -9f, -2f, 2f, 2f, 2f), PartPose.ZERO);
        p.addOrReplaceChild("blue2", CubeListBuilder.create().texOffs(0, 52).addBox(-3f, -9f, 1f, 2f, 2f, 2f), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CreamPieEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // вся анимация делается в рендерере поворотом PoseStack
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
