package com.fleny.shrugger;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.commands.arguments.SignedArgument;

public class MessageArgument implements SignedArgument<String> {
    private static final String SHRUG = "¯\\_(ツ)_/¯";

    public MessageArgument() {
    }

    public static void resolveChatMessage(CommandContext<CommandSourceStack> context, String name, Consumer<PlayerChatMessage> task) {
        String message = "";

        try {
            message = context.getArgument(name, String.class);
        } catch (IllegalArgumentException e) {
            // No message provided, use empty string
        }

        var sender = context.getSource();
        Component formatted = Component.literal(String.format("%s %s", message, SHRUG).trim());
        CommandSigningContext signingContext = sender.getSigningContext();
        PlayerChatMessage signedArgument = signingContext.getArgument(name);

        if (signedArgument != null) {
            resolveSignedMessage(task, sender, signedArgument.withUnsignedContent(formatted));
        } else {
            resolveDisguisedMessage(task, sender, PlayerChatMessage.system(message).withUnsignedContent(formatted));
        }
    }

    private static void resolveSignedMessage(Consumer<PlayerChatMessage> task, CommandSourceStack sender, PlayerChatMessage signedArgument) {
        MinecraftServer server = sender.getServer();
        CompletableFuture<FilteredText> filteredFuture = filterPlainText(sender, signedArgument);
        Component decorated = server.getChatDecorator().decorate(sender.getPlayer(), signedArgument.decoratedContent());
        sender.getChatMessageChainer().append(filteredFuture, (filtered) -> {
            PlayerChatMessage filteredMessage = signedArgument.withUnsignedContent(decorated).filter(filtered.mask());
            task.accept(filteredMessage);
        });
    }

    private static void resolveDisguisedMessage(Consumer<PlayerChatMessage> task, CommandSourceStack sender, PlayerChatMessage argument) {
        ChatDecorator decorator = sender.getServer().getChatDecorator();
        Component decorated = decorator.decorate(sender.getPlayer(), argument.decoratedContent());
        task.accept(argument.withUnsignedContent(decorated));
    }

    private static CompletableFuture<FilteredText> filterPlainText(CommandSourceStack sender, PlayerChatMessage message) {
        ServerPlayer player = sender.getPlayer();
        return player != null && message.hasSignatureFrom(player.getUUID()) ? player.getTextFilter().processStreamMessage(message.signedContent())
                : CompletableFuture.completedFuture(FilteredText.passThrough(message.signedContent()));
    }

    public String parse(StringReader reader) throws CommandSyntaxException {
        // 1. Grab the text remaining in the buffer
        String text = reader.getRemaining();

        // 2. Bound it to 256 characters if necessary
        if (text.length() > 256) {
            text = text.substring(0, 256);
        }

        // 3. CRITICAL: Advance the reader's cursor to the end of what you consumed!
        reader.setCursor(reader.getTotalLength());

        return text;
    }
}
