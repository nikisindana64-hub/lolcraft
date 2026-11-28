package dev.lolcraft.util;

import dev.lolcraft.LolCraft;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** Маленький планировщик «через N тиков»: нужен для цепочек звуков и анимаций. */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public final class DelayedTasks {
    private record Task(MinecraftServer server, int runAt, Runnable action) {
    }

    private static final List<Task> TASKS = new ArrayList<>();

    private DelayedTasks() {
    }

    public static void later(MinecraftServer server, int delayTicks, Runnable action) {
        TASKS.add(new Task(server, server.getTickCount() + Math.max(0, delayTicks), action));
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (TASKS.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();
        List<Task> due = new ArrayList<>();
        for (Task task : TASKS) {
            if (task.server() == server && task.runAt() <= now) {
                due.add(task);
            }
        }
        TASKS.removeAll(due);          // задачи могут добавлять новые, поэтому сначала убираем
        for (Task task : due) {
            task.action().run();
        }
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        TASKS.clear();
    }
}
