package dev.lolcraft.event;

import dev.lolcraft.LolCraft;
import dev.lolcraft.util.Confetti;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Креппер-шутник: вместо взрыва отменяем бабах и устраиваем салют. */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class PrankEvents {

    @SubscribeEvent
    public static void onExplosionStart(ExplosionEvent.Start event) {
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }
        Entity source = event.getExplosion().getDirectSourceEntity();
        if (source == null || !source.getTags().contains(RandomEvents.PRANK_TAG)) {
            return;
        }
        event.setCanceled(true);
        Confetti.burstWithSound(server, source.getX(), source.getY() + 1.0, source.getZ());
        Confetti.burst(server, source.getX(), source.getY() + 1.5, source.getZ(), 14, 0.9, 0.35);
    }
}
