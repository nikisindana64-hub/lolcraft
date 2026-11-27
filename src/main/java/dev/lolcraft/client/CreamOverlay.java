package dev.lolcraft.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.lolcraft.ClientConfig;
import dev.lolcraft.LolCraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Крем на экране. Фазы:
 * 1) 0..5 тиков: шлепок, брызги разлетаются от центра с «пружиной» (быстро раздувается и чуть оседает);
 * 2) до 35% времени: держится, чуть подрагивает;
 * 3) дальше сползает вниз, вытягиваясь, и открывает обзор сверху;
 * 4) последние ~0,9 с: тает.
 */
public class CreamOverlay implements LayeredDraw.Layer {
    public static final int VARIANTS = 3;
    private static final int TEX = 768;
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "cream_overlay");
    private static final ResourceLocation[] SPLATS = new ResourceLocation[VARIANTS];

    static {
        for (int i = 0; i < VARIANTS; i++) {
            SPLATS[i] = ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "textures/gui/cream_splat_" + i + ".png");
        }
    }

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, ID, new CreamOverlay());
    }

    private static float easeOutBack(float t) {
        float c1 = 1.9F, c3 = c1 + 1.0F;
        float u = t - 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (!CreamState.active || !ClientConfig.OVERLAY.get() || mc.options.hideGui
                || !mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        float partial = deltaTracker.getGameTimeDeltaPartialTick(false);
        float e = CreamState.elapsed(partial);
        float total = CreamState.total;
        int sw = g.guiWidth();
        int sh = g.guiHeight();
        float size = Math.max(sw, sh) * 1.3F;

        // 1) шлепок
        float impact = Mth.clamp(e / 5.0F, 0.0F, 1.0F);
        float scale = 0.3F + 0.7F * easeOutBack(impact);

        // 3) сползание
        float slideStart = total * 0.35F;
        float slideEnd = Math.max(slideStart + 1.0F, total - 6.0F);
        float slide = Mth.clamp((e - slideStart) / (slideEnd - slideStart), 0.0F, 1.0F);
        slide = slide * slide;
        float stretch = 1.0F + 0.7F * slide;
        float yOffset = slide * size * 0.95F;

        // 4) таяние
        float alpha = Mth.clamp((total - e) / 18.0F, 0.0F, 1.0F);

        // дрожь после удара
        float wobble = Mth.sin(e * 0.9F) * 2.2F * Math.max(0.0F, 1.0F - e / 24.0F);

        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(sw / 2.0F, sh / 2.0F + yOffset, 0.0F);
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(CreamState.tilt + wobble));
        pose.scale(CreamState.mirror ? -scale : scale, scale * stretch, 1.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1.0F, 1.0F, 1.0F, alpha);
        int half = Math.round(size / 2.0F);
        g.blit(SPLATS[CreamState.variant % VARIANTS], -half, -half, half * 2, half * 2, 0.0F, 0.0F, TEX, TEX, TEX, TEX);
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        pose.popPose();
    }
}
