package dev.lolcraft.event;

import dev.lolcraft.registry.ModBlocks;
import dev.lolcraft.registry.ModEntities;
import dev.lolcraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import dev.lolcraft.entity.CreamPieEntity;
import dev.lolcraft.entity.JokeMerchantEntity;
import dev.lolcraft.registry.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.monster.Creeper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * Список случайных событий. Каждое событие возвращает true, если удалось сработать
 * (например, дискотеке нужны жители рядом).
 */
public final class RandomEvents {
    public static final String HICCUP_KEY = "lolcraft_hiccup_until";
    public static final String DISCO_KEY = "lolcraft_disco_until";
    public static final String SQUEAK_KEY = "lolcraft_squeak_until";
    public static final String PRANK_TAG = "lolcraft_prank";

    public record Entry(String id, BiPredicate<ServerPlayer, ServerLevel> action) {
    }

    private static final List<Entry> ALL = List.of(
            new Entry("chicken_rain", RandomEvents::chickenRain),
            new Entry("banana_fever", RandomEvents::bananaFever),
            new Entry("sudden_flight", RandomEvents::suddenFlight),
            new Entry("hiccups", RandomEvents::hiccups),
            new Entry("village_disco", RandomEvents::villageDisco),
            new Entry("giant_chicken", RandomEvents::giantChicken),
            new Entry("joke_merchant", RandomEvents::spawnMerchant),
            new Entry("surprise", RandomEvents::surprise),
            new Entry("tiny_trouble", RandomEvents::tinyTrouble),
            new Entry("giant_mode", RandomEvents::giantMode),
            new Entry("cream_pie_rain", RandomEvents::creamPieRain),
            new Entry("prank_creeper", RandomEvents::prankCreeper),
            new Entry("squeaky_steps", RandomEvents::squeakySteps),
            new Entry("mob_party", RandomEvents::mobParty),
            new Entry("bean_day", RandomEvents::beanDay),
            new Entry("honk_storm", RandomEvents::honkStorm),
            new Entry("magic_hat", RandomEvents::magicHat));

    private static final String[] CHICKEN_NAMES = {
            "Генерал Кудах", "Курочка Ряба", "Чикен Ниндзя", "Боевая Курица",
            "Пернатый Дэвид", "Мама, я курица", "Кудахтинатор", "Яичный барон"
    };

    private RandomEvents() {
    }

    public static List<String> ids() {
        List<String> ids = new ArrayList<>();
        ids.add("random");
        for (Entry e : ALL) {
            ids.add(e.id());
        }
        return ids;
    }

    public static Entry byId(String id) {
        for (Entry e : ALL) {
            if (e.id().equals(id)) {
                return e;
            }
        }
        return null;
    }

    /** Запускает случайное применимое событие. Возвращает его id или null. */
    public static String runRandom(ServerPlayer player) {
        List<Entry> shuffled = new ArrayList<>(ALL);
        Collections.shuffle(shuffled);
        for (Entry e : shuffled) {
            if (e.action().test(player, player.serverLevel())) {
                return e.id();
            }
        }
        return null;
    }

    private static void tell(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal("§d[Событие] §f" + text));
    }

    /** Ищет клетку воздуха с твёрдым полом рядом с базовой точкой. */
    private static BlockPos findGround(ServerLevel level, BlockPos base) {
        for (int dy = 3; dy >= -4; dy--) {
            BlockPos c = base.above(dy);
            if (level.getBlockState(c).isAir()
                    && level.getBlockState(c.below()).isFaceSturdy(level, c.below(), Direction.UP)) {
                return c;
            }
        }
        return null;
    }

    // ---------- события ----------

    private static boolean chickenRain(ServerPlayer player, ServerLevel level) {
        RandomSource r = level.random;
        boolean sky = level.canSeeSky(player.blockPosition());
        for (int i = 0; i < 12; i++) {
            double spread = sky ? 12.0 : 4.0;
            double x = player.getX() + (r.nextDouble() - 0.5) * spread;
            double z = player.getZ() + (r.nextDouble() - 0.5) * spread;
            double y = player.getY() + (sky ? 14.0 + r.nextDouble() * 8.0 : 2.5);
            if (!level.getBlockState(BlockPos.containing(x, y, z)).isAir()) {
                x = player.getX();
                y = player.getY() + 1.5;
                z = player.getZ();
            }
            Chicken chicken = EntityType.CHICKEN.create(level);
            if (chicken == null) {
                continue;
            }
            chicken.moveTo(x, y, z, r.nextFloat() * 360.0F, 0.0F);
            if (r.nextBoolean()) {
                chicken.setCustomName(Component.literal(CHICKEN_NAMES[r.nextInt(CHICKEN_NAMES.length)]));
            }
            level.addFreshEntity(chicken);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.CHICKEN_AMBIENT, SoundSource.NEUTRAL, 2.0F, 0.7F);
        tell(player, "Куриный дождь! Лови пернатых.");
        return true;
    }

    private static boolean bananaFever(ServerPlayer player, ServerLevel level) {
        RandomSource r = level.random;
        int placed = 0;
        for (int i = 0; i < 30 && placed < 8; i++) {
            BlockPos base = player.blockPosition().offset(r.nextInt(11) - 5, 0, r.nextInt(11) - 5);
            BlockPos ground = findGround(level, base);
            if (ground != null && !ground.equals(player.blockPosition())) {
                level.setBlock(ground, ModBlocks.BANANA_PEEL.get().defaultBlockState(), 3);
                placed++;
            }
        }
        level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY() + 1.0, player.getZ(),
                new ItemStack(ModItems.BANANA.get(), 3)));
        tell(player, "Банановая лихорадка! Под ноги смотри, а то придётся лететь.");
        return true;
    }

    private static boolean suddenFlight(ServerPlayer player, ServerLevel level) {
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 4));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300));
        tell(player, "Гравитация взяла отпуск. Приятного полёта!");
        return true;
    }

    private static boolean hiccups(ServerPlayer player, ServerLevel level) {
        player.getPersistentData().putLong(HICCUP_KEY, level.getGameTime() + 600L);
        tell(player, "У тебя икота. Это продлится секунд тридцать.");
        return true;
    }

    private static boolean villageDisco(ServerPlayer player, ServerLevel level) {
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(40.0));
        if (villagers.isEmpty()) {
            return false;
        }
        long until = level.getGameTime() + 240L;
        for (Villager villager : villagers) {
            villager.getPersistentData().putLong(DISCO_KEY, until);
            villager.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240));
            villager.playSound(SoundEvents.VILLAGER_CELEBRATE, 1.0F, 1.0F);
        }
        tell(player, "В деревне дискотека! Жители пустились в пляс.");
        return true;
    }

    private static boolean giantChicken(ServerPlayer player, ServerLevel level) {
        Vec3 look = player.getLookAngle();
        BlockPos base = BlockPos.containing(player.getX() + look.x * 6.0, player.getY(), player.getZ() + look.z * 6.0);
        BlockPos spot = null;
        for (int dy = 0; dy <= 4; dy++) {
            BlockPos c = base.above(dy);
            if (level.getBlockState(c).isAir() && level.getBlockState(c.above()).isAir()
                    && level.getBlockState(c.above(2)).isAir()) {
                spot = c;
                break;
            }
        }
        if (spot == null) {
            return false;
        }
        Chicken chicken = EntityType.CHICKEN.create(level);
        if (chicken == null) {
            return false;
        }
        AttributeInstance scale = chicken.getAttribute(Attributes.SCALE);
        if (scale != null) {
            scale.setBaseValue(3.5);
        }
        AttributeInstance hp = chicken.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) {
            hp.setBaseValue(40.0);
        }
        chicken.setHealth(40.0F);
        chicken.setCustomName(Component.literal("§6Босс Курица"));
        chicken.setCustomNameVisible(true);
        chicken.eggTime = 40;
        chicken.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
        level.addFreshEntity(chicken);
        tell(player, "Из ниоткуда вышла Босс Курица. Она ничего не хочет. Просто смотрит.");
        return true;
    }

    /** Спавнит продавца приколов рядом с игроком (используется и командой /lolcraft shop). */
    public static boolean spawnMerchant(ServerPlayer player, ServerLevel level) {
        Vec3 look = player.getLookAngle();
        BlockPos base = BlockPos.containing(player.getX() + look.x * 4.0, player.getY(), player.getZ() + look.z * 4.0);
        BlockPos spot = findGround(level, base);
        if (spot == null) {
            spot = player.blockPosition();
        }
        JokeMerchantEntity merchant = ModEntities.JOKE_MERCHANT.get().create(level);
        if (merchant == null) {
            return false;
        }
        merchant.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
        merchant.setDespawnDelay(12000);
        merchant.setWanderTarget(player.blockPosition());
        level.addFreshEntity(merchant);
        tell(player, "Приехал Продавец приколов! Он уедет минут через десять.");
        return true;
    }

    private static boolean tinyTrouble(ServerPlayer player, ServerLevel level) {
        player.addEffect(new MobEffectInstance(ModEffects.SHRUNK, 600, 0, false, true, true));
        level.playSound(null, player.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.PLAYERS, 1.5F, 1.9F);
        tell(player, "Ты уменьшился. Теперь трава для тебя как лес, а курицы как драконы. 30 секунд.");
        return true;
    }

    private static boolean giantMode(ServerPlayer player, ServerLevel level) {
        player.addEffect(new MobEffectInstance(ModEffects.GIANT, 400, 0, false, true, true));
        level.playSound(null, player.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.PLAYERS, 1.5F, 0.5F);
        tell(player, "Ты вырос! Деревья теперь по пояс. 20 секунд величия.");
        return true;
    }

    /** Торты падают с неба вокруг игрока. */
    private static boolean creamPieRain(ServerPlayer player, ServerLevel level) {
        RandomSource r = level.random;
        boolean sky = level.canSeeSky(player.blockPosition());
        for (int i = 0; i < 10; i++) {
            double x = player.getX() + (r.nextDouble() - 0.5) * (sky ? 10.0 : 3.0);
            double z = player.getZ() + (r.nextDouble() - 0.5) * (sky ? 10.0 : 3.0);
            double y = player.getY() + (sky ? 9.0 + r.nextDouble() * 7.0 : 2.5);
            if (!level.getBlockState(BlockPos.containing(x, y, z)).isAir()) {
                x = player.getX();
                y = player.getY() + 2.2;
                z = player.getZ();
            }
            // Без владельца: можно попасть в кого угодно, в том числе в самого игрока.
            CreamPieEntity pie = new CreamPieEntity(ModEntities.CREAM_PIE.get(), level);
            pie.setPos(x, y, z);
            pie.setDeltaMovement((r.nextDouble() - 0.5) * 0.1, -0.2, (r.nextDouble() - 0.5) * 0.1);
            level.addFreshEntity(pie);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.SLIME_BLOCK_FALL, SoundSource.PLAYERS, 1.5F, 0.6F);
        tell(player, "С неба падают торты. Закрой лицо!");
        return true;
    }

    /** Креппер-шутник: громко шипит, но вместо взрыва хлопает конфетти (см. PrankEvents). */
    private static boolean prankCreeper(ServerPlayer player, ServerLevel level) {
        Vec3 look = player.getLookAngle();
        BlockPos base = BlockPos.containing(player.getX() + look.x * 5.0, player.getY(), player.getZ() + look.z * 5.0);
        BlockPos spot = findGround(level, base);
        if (spot == null) {
            return false;
        }
        Creeper creeper = EntityType.CREEPER.create(level);
        if (creeper == null) {
            return false;
        }
        creeper.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
        creeper.addTag(PRANK_TAG);
        creeper.setCustomName(Component.literal("§dКреппер-шутник"));
        creeper.setTarget(player);
        level.addFreshEntity(creeper);
        creeper.ignite();
        tell(player, "Шшшшшш... Подожди. А это точно креппер?");
        return true;
    }

    private static boolean squeakySteps(ServerPlayer player, ServerLevel level) {
        player.getPersistentData().putLong(SQUEAK_KEY, level.getGameTime() + 600L);
        tell(player, "Твои шаги теперь пищат. Это продлится секунд тридцать, красться бесполезно.");
        return true;
    }

    /** Все мобы вокруг (включая враждебных) забывают про агрессию и пускаются в пляс. */
    private static boolean mobParty(ServerPlayer player, ServerLevel level) {
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24.0));
        if (mobs.size() < 2) {
            return false;
        }
        long until = level.getGameTime() + 200L;
        for (Mob mob : mobs) {
            mob.getPersistentData().putLong(DISCO_KEY, until);
            mob.setTarget(null);
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 2.0F, 0.8F);
        tell(player, "Вечеринка для всех! Даже враги сегодня друзья. Недолго.");
        return true;
    }

    /** 15 секунд все вокруг, включая тебя, хонкают и пускают ноты. */
    private static boolean honkStorm(ServerPlayer player, ServerLevel level) {
        long until = level.getGameTime() + 300L;
        List<LivingEntity> all = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(24.0));
        for (LivingEntity e : all) {
            e.getPersistentData().putLong(HonkEvents.HONK_KEY, until);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PUFFER_FISH_STING, SoundSource.NEUTRAL, 2.0F, 0.5F);
        tell(player, "Хонк-шторм! Все вокруг гудят, как стая озабоченных гусей.");
        return true;
    }

    /** Из воздуха вокруг игрока выскакивает стайка кроликов. */
    private static boolean magicHat(ServerPlayer player, ServerLevel level) {
        int spawned = 0;
        for (int i = 0; i < 7; i++) {
            double a = i * (Math.PI * 2.0 / 7.0);
            BlockPos base = BlockPos.containing(player.getX() + Math.cos(a) * 2.5, player.getY(), player.getZ() + Math.sin(a) * 2.5);
            BlockPos spot = findGround(level, base);
            if (spot == null) {
                continue;
            }
            Rabbit rabbit = EntityType.RABBIT.create(level);
            if (rabbit == null) {
                continue;
            }
            rabbit.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
            rabbit.setCustomName(Component.literal("Кролик из шляпы"));
            level.addFreshEntity(rabbit);
            level.sendParticles(ParticleTypes.POOF, rabbit.getX(), rabbit.getY() + 0.3, rabbit.getZ(), 12, 0.2, 0.2, 0.2, 0.03);
            spawned++;
        }
        if (spawned == 0) {
            return false;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 1.5F, 1.2F);
        tell(player, "Кто-то где-то потерял шляпу. Угадай, откуда столько кроликов.");
        return true;
    }

    private static boolean beanDay(ServerPlayer player, ServerLevel level) {
        level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY() + 1.0, player.getZ(),
                new ItemStack(ModItems.BEANS.get(), 2)));
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.5F, 0.6F);
        tell(player, "Сегодня день бобов. Выбирай, на кого ты в этот раз обидишься.");
        return true;
    }

    private static boolean surprise(ServerPlayer player, ServerLevel level) {
        level.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY() + 1.0, player.getZ(),
                80, 1.0, 1.0, 1.0, 0.2);
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 2.0F, 1.0F);
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 2.0F, 1.0F);
        level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY() + 1.0, player.getZ(),
                new ItemStack(ModItems.PARTY_POPPER.get(), 2)));
        tell(player, "Сюрприз! С днём рождения! Или не с днём рождения, но хлопушки всё равно держи.");
        return true;
    }
}
