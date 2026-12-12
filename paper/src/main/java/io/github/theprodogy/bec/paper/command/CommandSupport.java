package io.github.theprodogy.bec.paper.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.github.theprodogy.bec.command.EcActions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.List;
import java.util.function.Supplier;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

final class CommandSupport {

    private CommandSupport() {
    }

    static CommandSender sender(CommandContext<CommandSourceStack> context) {
        Entity executor = context.getSource().getExecutor();
        return executor instanceof Player player ? player : context.getSource().getSender();
    }

    static int done(Runnable action) {
        action.run();
        return Command.SINGLE_SUCCESS;
    }

    static SuggestionProvider<CommandSourceStack> players() {
        return (context, builder) -> {
            EcActions.onlineNames(builder.getRemainingLowerCase()).forEach(builder::suggest);
            return builder.buildFuture();
        };
    }

    static SuggestionProvider<CommandSourceStack> options(Supplier<List<String>> options) {
        return (context, builder) -> {
            EcActions.filter(options.get(), builder.getRemainingLowerCase()).forEach(builder::suggest);
            return builder.buildFuture();
        };
    }
}
