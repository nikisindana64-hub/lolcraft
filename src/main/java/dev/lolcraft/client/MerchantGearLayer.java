package dev.lolcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.lolcraft.LolCraft;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.WanderingTrader;

import java.util.NoSuchElementException;

/**
 * Клоунский реквизит продавца приколов, нарисованный поверх ванильной модели жителя:
 * цилиндр с лентой и пульсирующим цветком, радужные пряди, оборка и бабочка, золотые пуговицы,
 * огромные ботинки и три мячика, которые он жонглирует. Всё анимируется от ageInTicks.
 * Текстура merchant_gear.png: 10 областей 8x16, номер области выбирает часть коробки.
 */
public class MerchantGearLayer extends RenderLayer<WanderingTrader, VillagerModel<WanderingTrader>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "textures/entity/merchant_gear.png");
    private static final int WHITE = 0xFFFFFFFF;
    private static final float REGIONS = 10.0F;

    private static final int FELT = 0, BAND = 1, FLOWER = 2, BOW = 3, SHOE = 4, BALL = 5, GOLD = 7, RUFFLE = 8, HAIR = 9;

    public MerchantGearLayer(RenderLayerParent<WanderingTrader, VillagerModel<WanderingTrader>> parent) {
        super(parent);
    }

    private static void box(PoseStack ps, VertexConsumer vc, int light, int region,
                            float x0, float y0, float z0, float x1, float y1, float z1) {
        float u0 = region / REGIONS;
        float u1 = (region + 1) / REGIONS;
        HeadGeometry.box(ps.last(), vc, light, WHITE, x0, y0, z0, x1, y1, z1, u0, u1, u0, u1, true);
    }

    private static ModelPart part(ModelPart root, String name) {
        try {
            return root.getChild(name);
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buffer, int light, WanderingTrader entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float age,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) {
            return;
        }
        ModelPart root = getParentModel().root();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        ModelPart head = part(root, "head");
        if (head != null) {
            renderHead(ps, vc, light, head, age, limbSwingAmount);
        }
        ModelPart body = part(root, "body");
        if (body != null) {
            ps.pushPose();
            body.translateAndRotate(ps);
            renderBody(ps, vc, light, age);
            ps.popPose();
        }
        for (String legName : new String[]{"right_leg", "left_leg"}) {
            ModelPart leg = part(root, legName);
            if (leg != null) {
                ps.pushPose();
                leg.translateAndRotate(ps);
                // огромный башмак: длиннее ноги вперёд (-Z), нижний край у пола
                box(ps, vc, light, SHOE, -2.9F, 9.4F, -6.4F, 2.9F, 12.0F, 2.5F);
                ps.popPose();
            }
        }
        if (!entity.isTrading()) {
            renderBalls(ps, vc, light, age);
        }
    }

    private void renderHead(PoseStack ps, VertexConsumer vc, int light, ModelPart head, float age, float swing) {
        float[] b = HeadGeometry.bounds(head);
        if (b == null) {
            b = new float[]{-4.0F, -10.0F, -4.0F, 4.0F, 0.0F, 4.0F};
        }
        ps.pushPose();
        head.translateAndRotate(ps);

        // радужные пряди по бокам, чуть пружинят
        float sway = 1.0F + 0.05F * Mth.sin(age * 0.2F);
        box(ps, vc, light, HAIR, b[0] - 3.0F, b[1] + 0.8F, b[2] + 1.0F, b[0] + 0.2F, b[1] + 4.8F * sway, b[5] - 0.5F);
        box(ps, vc, light, HAIR, b[3] - 0.2F, b[1] + 0.8F, b[2] + 1.0F, b[3] + 3.0F, b[1] + 4.8F * sway, b[5] - 0.5F);

        // цилиндр: наклоняется вокруг макушки и подпрыгивает на ходу
        float cx = (b[0] + b[3]) / 2.0F;
        float cz = (b[2] + b[5]) / 2.0F;
        ps.pushPose();
        ps.translate(cx / 16.0F, (b[1] - 0.4F * swing * Mth.abs(Mth.sin(age * 0.6F))) / 16.0F, cz / 16.0F);
        ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * 0.08F) * 4.0F));
        ps.mulPose(Axis.XP.rotationDegrees(Mth.sin(age * 0.06F + 1.0F) * 2.5F));
        ps.translate(-cx / 16.0F, -b[1] / 16.0F, -cz / 16.0F);
        box(ps, vc, light, FELT, b[0] - 2.8F, b[1] - 1.0F, b[2] - 2.8F, b[3] + 2.8F, b[1] + 0.3F, b[5] + 2.8F);   // поля
        box(ps, vc, light, FELT, b[0] - 0.2F, b[1] - 8.6F, b[2] - 0.2F, b[3] + 0.2F, b[1] - 1.0F, b[5] + 0.2F);   // тулья
        box(ps, vc, light, BAND, b[0] - 0.5F, b[1] - 2.8F, b[2] - 0.5F, b[3] + 0.5F, b[1] - 1.0F, b[5] + 0.5F);   // лента
        // цветок-брызгалка: пульсирует, как будто собирается брызнуть
        float pulse = 1.0F + 0.18F * Mth.sin(age * 0.45F);
        float fx = b[0] + 1.6F, fy = b[1] - 3.6F, fz = b[2] - 0.9F;
        ps.pushPose();
        ps.translate(fx / 16.0F, fy / 16.0F, fz / 16.0F);
        ps.scale(pulse, pulse, pulse);
        ps.translate(-fx / 16.0F, -fy / 16.0F, -fz / 16.0F);
        box(ps, vc, light, FLOWER, fx - 1.4F, fy - 1.4F, fz - 0.7F, fx + 1.4F, fy + 1.4F, fz + 0.7F);
        ps.popPose();
        ps.popPose();

        ps.popPose();
    }

    private void renderBody(PoseStack ps, VertexConsumer vc, int light, float age) {
        // оборка вокруг шеи
        box(ps, vc, light, RUFFLE, -5.2F, -0.8F, -4.3F, 5.2F, 1.6F, 4.3F);
        // бабочка: два крыла и узелок, слегка подёргивается
        float tw = 1.0F + 0.06F * Mth.sin(age * 0.9F);
        ps.pushPose();
        ps.translate(0.0F, 2.8F / 16.0F, -4.0F / 16.0F);
        ps.scale(tw, 1.0F, 1.0F);
        ps.translate(0.0F, -2.8F / 16.0F, 4.0F / 16.0F);
        box(ps, vc, light, BOW, -4.3F, 1.5F, -4.7F, -0.7F, 4.2F, -3.7F);
        box(ps, vc, light, BOW, 0.7F, 1.5F, -4.7F, 4.3F, 4.2F, -3.7F);
        box(ps, vc, light, BOW, -0.9F, 2.0F, -5.0F, 0.9F, 3.7F, -3.6F);
        ps.popPose();
        // золотые пуговицы
        for (float y : new float[]{6.2F, 9.6F, 13.0F}) {
            box(ps, vc, light, GOLD, -0.8F, y, -4.2F, 0.8F, y + 1.6F, -3.5F);
        }
    }

    private void renderBalls(PoseStack ps, VertexConsumer vc, int light, float age) {
        for (int i = 0; i < 3; i++) {
            float theta = age * 0.24F + i * (Mth.TWO_PI / 3.0F);
            float x = 7.5F * Mth.cos(theta);
            // дуга вверх при sin > 0, внизу мячик «лежит» в ладони
            float y = 7.0F - 6.5F * Math.max(0.0F, Mth.sin(theta));
            float z = -7.0F;
            ps.pushPose();
            ps.translate(x / 16.0F, y / 16.0F, z / 16.0F);
            ps.mulPose(Axis.YP.rotationDegrees(age * 13.0F + i * 40.0F));
            ps.mulPose(Axis.XP.rotationDegrees(age * 9.0F));
            box(ps, vc, light, BALL + i, -1.3F, -1.3F, -1.3F, 1.3F, 1.3F, 1.3F);
            ps.popPose();
        }
    }
}
