package dev.lolcraft.client;

import dev.lolcraft.ClientConfig;
import dev.lolcraft.LolCraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Тряска камеры в момент попадания торта. Состояние торта обновляется в ClientEffectEvents. */
@EventBusSubscriber(modid = LolCraft.MOD_ID, value = Dist.CLIENT)
public class CreamClientEvents {
    private static final float SHAKE_TICKS = 9.0F;

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!CreamState.active || !ClientConfig.SHAKE.get()) {
            return;
        }
        float e = CreamState.elapsed((float) event.getPartialTick());
        if (e >= SHAKE_TICKS) {
            return;
        }
        float k = 1.0F - e / SHAKE_TICKS;
        event.setRoll(event.getRoll() + Mth.sin(e * 2.8F) * 3.5F * k);
        event.setPitch(event.getPitch() - 2.5F * k);
    }
}
