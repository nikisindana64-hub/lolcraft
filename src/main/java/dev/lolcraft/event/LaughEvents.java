package dev.lolcraft.event;

import dev.lolcraft.LolCraft;
import dev.lolcraft.util.LaughTrack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

/** Закадровый смех над падениями и смертями игроков. Банановая кожура и торт вызывают его сами. */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class LaughEvents {

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getDistance() > 3.5F
                && player.level() instanceof ServerLevel level) {
            LaughTrack.play(level, player.getX(), player.getY(), player.getZ());
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.level() instanceof ServerLevel level) {
            LaughTrack.play(level, player.getX(), player.getY(), player.getZ());
        }
    }
}
