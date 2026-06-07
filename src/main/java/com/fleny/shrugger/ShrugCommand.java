package com.fleny.shrugger;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ChatType;

public class ShrugCommand {
    public static final LiteralArgumentBuilder<CommandSourceStack> command = Commands
            .literal("shrug")
            .then(Commands.argument("message", new MessageArgument()).executes(ShrugCommand::execute))
            .executes(ShrugCommand::execute);

    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var source = context.getSource();

        var playerList = source.getServer().getPlayerList();

        MessageArgument.resolveChatMessage(context, "message", chatMessage -> {
            playerList.broadcastChatMessage(chatMessage, source, ChatType.bind(ChatType.CHAT, source));
        });

        return 1;
    }
}
