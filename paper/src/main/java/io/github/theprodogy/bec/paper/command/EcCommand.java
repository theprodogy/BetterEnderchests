package io.github.theprodogy.bec.paper.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.github.theprodogy.bec.command.EcActions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;

public final class EcCommand {

    private EcCommand() {
    }

    public static LiteralCommandNode<CommandSourceStack> build(EcActions actions) {
        return Commands.literal("ec")
                .executes(c -> CommandSupport.done(() -> actions.open(CommandSupport.sender(c))))
                .then(Commands.literal("invite")
                        .then(Commands.argument("player", StringArgumentType.word()).suggests(CommandSupport.players())
                                .executes(c -> CommandSupport.done(() -> actions.invite(CommandSupport.sender(c),
                                        StringArgumentType.getString(c, "player"))))))
                .then(Commands.literal("uninvite")
                        .then(Commands.argument("player", StringArgumentType.word()).suggests(CommandSupport.players())
                                .executes(c -> CommandSupport.done(() -> actions.uninvite(CommandSupport.sender(c),
                                        StringArgumentType.getString(c, "player"))))))
                .then(Commands.literal("guests")
                        .executes(c -> CommandSupport.done(() -> actions.guests(CommandSupport.sender(c)))))
                .then(AdminNode.build(actions))
                .then(Commands.argument("owner", StringArgumentType.word()).suggests(CommandSupport.players())
                        .executes(c -> CommandSupport.done(() -> actions.openShared(CommandSupport.sender(c),
                                StringArgumentType.getString(c, "owner")))))
                .build();
    }
}
