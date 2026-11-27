package dev.lolcraft.event;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.lolcraft.LolCraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /lolcraft event &lt;id|random&gt;  запустить событие на себе (нужны права оператора)
 * /lolcraft shop              позвать продавца приколов
 */
@EventBusSubscriber(modid = LolCraft.MOD_ID)
public class ModCommands {
    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("lolcraft")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("event")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(RandomEvents.ids(), builder))
                                .executes(ModCommands::runEvent)))
                .then(Commands.literal("shop")
                        .executes(ModCommands::callShop)));
    }

    private static int runEvent(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String id = StringArgumentType.getString(ctx, "id");

        if (id.equals("random")) {
            String ran = RandomEvents.runRandom(player);
            if (ran == null) {
                ctx.getSource().sendFailure(Component.literal("Ни одно событие не подошло."));
                return 0;
            }
            ctx.getSource().sendSuccess(() -> Component.literal("Запущено событие: " + ran), false);
            return 1;
        }

        RandomEvents.Entry entry = RandomEvents.byId(id);
        if (entry == null) {
            ctx.getSource().sendFailure(Component.literal("Нет такого события: " + id));
            return 0;
        }
        if (!entry.action().test(player, player.serverLevel())) {
            ctx.getSource().sendFailure(Component.literal("Событию " + id + " сейчас не хватает условий (например, жителей рядом)."));
            return 0;
        }
        return 1;
    }

    private static int callShop(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        return RandomEvents.spawnMerchant(player, player.serverLevel()) ? 1 : 0;
    }
}
