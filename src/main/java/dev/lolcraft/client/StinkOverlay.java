package dev.lolcraft.client;

import com.mojang.blaze3d.systems.RenderSystem;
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
 * Экран вонючки: пульсирующий зелёный налёт, тёмно-зелёная виньетка сверху и снизу
 * и волнистые струйки вони, которые поднимаются снизу вверх с разной скоростью.
 * Плавно появляется в начале эффекта и гаснет в конце.
 */
public class StinkOverlay implements LayeredDraw.Layer {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "stink_overlay");
    private static final ResourceLocation LINES =
            ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "textures/gui/stink_lines.png");
    private static final int COLUMNS = 7;

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, ID, new StinkOverlay());
    }

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        EffectState.Tracker stink = EffectState.STINK;
        if (!stink.active || mc.player == null || !ClientConfig.OVERLAY.get() || mc.options.hideGui
                || !mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        float partial = deltaTracker.getGameTimeDeltaPartialTick(false);
        float t = mc.player.tickCount + partial;
        float fade = Math.min(Mth.clamp(stink.elapsed(partial) / 15.0F, 0.0F, 1.0F),
                Mth.clamp(stink.left(partial) / 30.0F, 0.0F, 1.0F));
        if (fade <= 0.0F) {
            return;
        }
        int sw = g.guiWidth();
        int sh = g.guiHeight();

        // налёт, пульсирует примерно раз в 2,5 секунды
        float pulse = 0.7F + 0.3F * Mth.sin(t * 0.12F);
        int tint = (int) (fade * pulse * 64.0F);
        g.fill(0, 0, sw, sh, (tint << 24) | 0x6BA81E);

        // виньетка: верх и низ темнее
        int va = (int) (fade * 140.0F);
        int dark = 0x3C6410;
        g.fillGradient(0, 0, sw, sh / 3, (va << 24) | dark, dark);
        g.fillGradient(0, sh * 2 / 3, sw, sh, dark, (va << 24) | dark);

        // поднимающиеся струйки
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int lineH = Math.round(sh * 0.6F);
        int lineW = lineH / 3;            // текстура 32x96
        for (int i = 0; i < COLUMNS; i++) {
            float phase = (t * 0.011F * (0.6F + 0.12F * i) + i * 0.37F) % 1.0F;
            float x = (i + 0.5F) * sw / COLUMNS + Mth.sin(t * 0.05F + i * 1.7F) * sw * 0.03F - lineW / 2.0F;
            float y = sh - phase * (sh + lineH);
            g.setColor(1.0F, 1.0F, 1.0F, fade * 0.6F * (1.0F - phase * 0.6F));
            g.blit(LINES, Math.round(x), Math.round(y), lineW, lineH, 0.0F, 0.0F, 32, 96, 32, 96);
        }
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
