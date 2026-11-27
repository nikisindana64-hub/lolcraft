package dev.lolcraft.event;

import dev.lolcraft.Config;
import dev.lolcraft.LolCraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Запускает случайные события по таймеру и обрабатывает эффекты вроде икоты и дискотеки. */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class EventScheduler {
    private static final Random RANDOM = new Random();
    private static long nextEventTick = Long.MAX_VALUE;

    private static void scheduleNext(MinecraftServer server) {
        int min = Config.MIN_MINUTES.get();
        int max = Math.max(min, Config.MAX_MINUTES.get());
        int minutes = min + (max > min ? RANDOM.nextInt(max - min + 1) : 0);
        nextEventTick = server.getTickCount() + minutes * 1200L;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        scheduleNext(event.getServer());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (!Config.SPEC.isLoaded() || !Config.RANDOM_EVENTS.get()) {
            return;
        }
        if (server.getTickCount() < nextEventTick) {
            return;
        }
        scheduleNext(server);

        List<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!p.isSpectator() && p.isAlive()) {
                players.add(p);
            }
        }
        if (players.isEmpty()) {
            return;
        }
        RandomEvents.runRandom(players.get(RANDOM.nextInt(players.size())));
    }

    /** Икота у игроков и танцы у жителей: небольшие эффекты, которые тикают по таймеру. */
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        CompoundTag data = entity.getPersistentData();
        if (data.isEmpty()) {
            return;
        }
        long now = entity.level().getGameTime();

        if (entity instanceof ServerPlayer player) {
            if (data.getLong(RandomEvents.HICCUP_KEY) > now && now % 25L == 0L && player.onGround()) {
                Vec3 dm = player.getDeltaMovement();
                player.setDeltaMovement(dm.x, 0.42, dm.z);
                player.hurtMarked = true;
                player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP,
                        SoundSource.PLAYERS, 1.0F, 1.8F);
                player.displayClientMessage(Component.literal("ИК!"), true);
            }
            // Пищащие шаги: звук раз в 7 тиков, пока игрок идёт по земле.
            if (data.getLong(RandomEvents.SQUEAK_KEY) > now && now % 7L == 0L && player.onGround()
                    && player.getDeltaMovement().horizontalDistanceSqr() > 0.0009) {
                float pitch = 1.7F + player.getRandom().nextFloat() * 0.6F;
                player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PUFFER_FISH_STING, SoundSource.PLAYERS, 0.8F, pitch);
            }
        } else if (entity instanceof Mob mob) {
            // Танцует любой моб с меткой: жители, зомби, скелеты и так далее.
            if (data.getLong(RandomEvents.DISCO_KEY) > now && mob.level() instanceof ServerLevel server) {
                if (mob.getTarget() != null) {
                    mob.setTarget(null);
                }
                if (now % 8L == 0L && mob.onGround()) {
                    Vec3 dm = mob.getDeltaMovement();
                    mob.setDeltaMovement(dm.x, 0.45, dm.z);
                    server.sendParticles(ParticleTypes.NOTE, mob.getX(), mob.getY() + mob.getBbHeight() + 0.4,
                            mob.getZ(), 1, 0.3, 0.2, 0.3, 1.0);
                }
            }
        }
    }
}
