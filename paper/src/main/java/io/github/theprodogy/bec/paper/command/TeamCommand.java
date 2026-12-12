package io.github.theprodogy.bec.paper.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.github.theprodogy.bec.command.EcActions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;

public final class TeamCommand {

    private TeamCommand() {
    }

    public static LiteralCommandNode<CommandSourceStack> build(EcActions actions) {
        return Commands.literal("teamec")
                .executes(c -> CommandSupport.done(() -> actions.team(CommandSupport.sender(c))))
                .build();
    }
}
