package io.github.theprodogy.bec.paper.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.github.theprodogy.bec.command.EcActions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;

public final class SeeCommand {

    private SeeCommand() {
    }

    public static LiteralCommandNode<CommandSourceStack> build(EcActions actions) {
        return Commands.literal("ecsee")
                .requires(source -> source.getSender().hasPermission("bec.see"))
                .executes(c -> CommandSupport.done(() -> actions.usage(CommandSupport.sender(c), "usage-see")))
                .then(Commands.argument("player", StringArgumentType.word()).suggests(CommandSupport.players())
                        .executes(c -> CommandSupport.done(() -> actions.see(CommandSupport.sender(c),
                                StringArgumentType.getString(c, "player"), 1)))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(c -> CommandSupport.done(() -> actions.see(CommandSupport.sender(c),
                                        StringArgumentType.getString(c, "player"), IntegerArgumentType.getInteger(c, "page"))))))
                .build();
    }
}
