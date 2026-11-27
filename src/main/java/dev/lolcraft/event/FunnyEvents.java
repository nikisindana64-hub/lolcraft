package dev.lolcraft.event;

import dev.lolcraft.LolCraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Random;

@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class FunnyEvents {
    private static final Random RANDOM = new Random();

    private static final String[] WELCOME = {
            "Добро пожаловать! Куры уже знают, где ты живёшь.",
            "Привет! Кожура на полу — не твоя вина, но твоя проблема.",
            "Не наступай на подушку. Или наступай, нам интересно."
    };

    private static final String[] DEATH_COMMENTS = {
            "Press F to pay respects.",
            "Это было эффектно. И глупо.",
            "Куры сохраняют минуту молчания (кудах).",
            "Он хотел как лучше.",
            "Респект. Нет, правда, красиво ушёл."
    };

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        event.getEntity().sendSystemMessage(
                Component.literal("§e" + WELCOME[RANDOM.nextInt(WELCOME.length)]));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        server.getPlayerList().broadcastSystemMessage(
                Component.empty()
                        .append(Component.literal("§7[Куриный совет] "))
                        .append(player.getDisplayName())
                        .append(Component.literal("§7: " + DEATH_COMMENTS[RANDOM.nextInt(DEATH_COMMENTS.length)])),
                false);
    }
}
