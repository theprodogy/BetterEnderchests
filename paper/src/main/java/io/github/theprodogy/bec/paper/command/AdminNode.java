package io.github.theprodogy.bec.paper.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.theprodogy.bec.command.EcActions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import java.util.ArrayList;
import java.util.List;

final class AdminNode {

    private AdminNode() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> build(EcActions actions) {
        return Commands.literal("admin")
                .requires(source -> source.getSender().hasPermission("bec.admin"))
                .executes(c -> CommandSupport.done(() -> actions.usage(CommandSupport.sender(c), "usage-admin")))
                .then(Commands.literal("reload")
                        .executes(c -> CommandSupport.done(() -> actions.reload(CommandSupport.sender(c)))))
                .then(Commands.literal("setrows")
                        .then(Commands.argument("player", StringArgumentType.word()).suggests(CommandSupport.players())
                                .then(Commands.argument("rows", IntegerArgumentType.integer(3, 6))
                                        .executes(c -> CommandSupport.done(() -> actions.setRows(CommandSupport.sender(c),
                                                StringArgumentType.getString(c, "player"), IntegerArgumentType.getInteger(c, "rows")))))))
                .then(Commands.literal("setpages")
                        .then(Commands.argument("player", StringArgumentType.word()).suggests(CommandSupport.players())
                                .then(Commands.argument("pages", IntegerArgumentType.integer(1))
                                        .executes(c -> CommandSupport.done(() -> actions.setPages(CommandSupport.sender(c),
                                                StringArgumentType.getString(c, "player"), IntegerArgumentType.getInteger(c, "pages")))))))
                .then(Commands.literal("reset")
                        .then(Commands.argument("player", StringArgumentType.word()).suggests(CommandSupport.players())
                                .executes(c -> CommandSupport.done(() -> actions.reset(CommandSupport.sender(c),
                                        StringArgumentType.getString(c, "player"))))))
                .then(Commands.literal("backup")
                        .executes(c -> CommandSupport.done(() -> actions.backup(CommandSupport.sender(c)))))
                .then(Commands.literal("backups")
                        .executes(c -> CommandSupport.done(() -> actions.backups(CommandSupport.sender(c)))))
                .then(Commands.literal("restore")
                        .then(Commands.argument("backup", StringArgumentType.word()).suggests(CommandSupport.options(actions::backupNames))
                                .then(Commands.argument("target", StringArgumentType.word()).suggests(CommandSupport.options(AdminNode::targets))
                                        .executes(c -> CommandSupport.done(() -> actions.restore(CommandSupport.sender(c),
                                                StringArgumentType.getString(c, "backup"), StringArgumentType.getString(c, "target"), false)))
                                        .then(Commands.literal("confirm")
                                                .executes(c -> CommandSupport.done(() -> actions.restore(CommandSupport.sender(c),
                                                        StringArgumentType.getString(c, "backup"),
                                                        StringArgumentType.getString(c, "target"), true)))))));
    }

    private static List<String> targets() {
        List<String> out = new ArrayList<>(EcActions.onlineNames(""));
        out.add("all");
        return out;
    }
}
