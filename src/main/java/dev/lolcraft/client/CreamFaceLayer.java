package dev.lolcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.lolcraft.LolCraft;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Слой «торт на лице»: на голове любого моба или игрока с эффектом лежит слой крема с ягодами
 * и кусочками бисквита. Размер берётся из самого большого куба головы (см. HeadGeometry), поэтому
 * работает и на людях, и на свиньях, и на курицах. Сначала крем с хлопком налипает, потом сползает
 * вниз и в последние секунды тает.
 */
public class CreamFaceLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "textures/entity/cream_face.png");

    /** Длительность эффекта, замеченная при первом появлении, нужна для прогресса сползания. */
    private static final Map<LivingEntity, Integer> TOTALS = new WeakHashMap<>();

    public CreamFaceLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) {
            return;
        }
        MobEffectInstance effect = entity.getEffect(ModEffects.CREAM_FACE);
        if (effect == null || !(getParentModel() instanceof HeadedModel headed)) {
            return;
        }
        ModelPart head = headed.getHead();
        float[] b = HeadGeometry.bounds(head);
        if (b == null) {
            return;
        }

        float remaining = effect.getDuration() - partialTick;
        int total = TOTALS.merge(entity, effect.getDuration(), Math::max);
        float elapsed = Math.max(0.0F, total - remaining);
        float progress = Mth.clamp(elapsed / Math.max(1.0F, total), 0.0F, 1.0F);

        float alpha = Mth.clamp(remaining / 16.0F, 0.0F, 1.0F);   // последние ~0,8 с тает
        float squish = Mth.clamp(elapsed / 3.0F, 0.0F, 1.0F);     // в первые 3 тика шлёпается на лицо
        float sag = progress * 1.6F;                              // сползает вниз, в пикселях модели

        float x0 = b[0] - 0.6F, x1 = b[3] + 0.6F;
        float y0 = b[1] - 0.4F, y1 = b[4] + 1.6F;                 // низ с запасом: тут свисают подтёки
        float z0 = b[2] - 1.2F, z1 = b[2] + 0.6F;

        poseStack.pushPose();
        head.translateAndRotate(poseStack);
        float front = b[2] / 16.0F;
        poseStack.translate(0.0F, sag / 16.0F, front);
        poseStack.scale(1.0F, 1.0F, 0.25F + 0.75F * squish);
        poseStack.translate(0.0F, 0.0F, -front);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        int argb = ((int) (alpha * 255.0F) << 24) | 0xFFFFFF;
        // фронт: левая половина текстуры, остальные грани: правая; задней грани нет, она в голове
        HeadGeometry.box(poseStack.last(), vc, packedLight, argb, x0, y0, z0, x1, y1, z1,
                0.0F, 0.5F, 0.5F, 1.0F, false);
        poseStack.popPose();
    }
}
