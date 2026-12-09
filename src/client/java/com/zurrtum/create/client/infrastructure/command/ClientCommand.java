package com.zurrtum.create.client.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.*;

public interface ClientCommand extends Command<SuggestionContext> {
    default void run(ParseResults<SuggestionContext> command, String commandString) {
        try {
            if (command.getExceptions().size() == 1) {
                throw command.getExceptions().values().iterator().next();
            }
            run(command.getContext().build(commandString));
        } catch (CommandSyntaxException e) {
            CommandExceptionType type = e.getType();
            if (type != CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand() && type != CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException()) {
                Minecraft.getInstance().gui.chatListener()
                    .handleSystemMessage(
                        Component.empty().append(ComponentUtils.fromMessage(e.getRawMessage()))
                            .withStyle(ChatFormatting.RED), false
                    );
                if (e.getInput() != null && e.getCursor() >= 0) {
                    int cursor = Math.min(e.getInput().length(), e.getCursor());
                    MutableComponent context = Component.empty().withStyle(ChatFormatting.GRAY)
                        .withStyle(s -> s.withClickEvent(new ClickEvent.SuggestCommand("/" + commandString)));
                    if (cursor > 10) {
                        context.append(CommonComponents.ELLIPSIS);
                    }
                    context.append(e.getInput().substring(Math.max(0, cursor - 10), cursor));
                    if (cursor < e.getInput().length()) {
                        Component remaining = Component.literal(e.getInput().substring(cursor))
                            .withStyle(ChatFormatting.RED, ChatFormatting.UNDERLINE);
                        context.append(remaining);
                    }
                    context.append(Component.translatable("command.context.here")
                        .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
                    Minecraft.getInstance().gui.chatListener()
                        .handleSystemMessage(Component.empty().append(context).withStyle(ChatFormatting.RED), false);
                }
            }
        } catch (Exception e) {
            String message = e.getMessage();
            Component text =
                message == null ? CommonComponents.EMPTY : Component.literal(message).withStyle(ChatFormatting.RED);
            Minecraft.getInstance().gui.chatListener().handleSystemMessage(text, false);
        }
    }

    static LiteralArgumentBuilder<SuggestionContext> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    static LiteralArgumentBuilder<SuggestionContext> literal(String name, ClientCommand command) {
        // 26.4: register the original ClientCommand through a marker so that
        // ClientPacketListenerMixin can recognize and run it locally with the original
        // ParseResults (literal nodes are intercepted the same way as argument nodes).
        return LiteralArgumentBuilder.<SuggestionContext>literal(name).executes(new ClientCommandMarker(command));
    }

    static <T> RequiredArgumentBuilder<SuggestionContext, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    /**
     * Marker attached to the brigadier {@code executes} command so that
     * {@code ClientPacketListenerMixin} can recognize a Create client command node
     * (including argument nodes) and run it locally with the original {@link ParseResults}.
     */
    static <T> RequiredArgumentBuilder<SuggestionContext, T> argument(
        String name,
        ArgumentType<T> type,
        ClientCommand command
    ) {
        // 26.4: register the original ClientCommand directly on the node (wrapped in a
        // marker) so ClientPacketListenerMixin can recognize and run it locally with the
        // original ParseResults. No null-parse lambda.
        RequiredArgumentBuilder<SuggestionContext, T> builder = RequiredArgumentBuilder.argument(name, type);
        builder.executes(new ClientCommandMarker(command));
        return builder;
    }

    /**
     * Wraps a {@link ClientCommand} as the brigadier {@code executes} target and records
     * the original command for local execution.
     */
    final class ClientCommandMarker implements Command<SuggestionContext> {
        public final ClientCommand command;

        ClientCommandMarker(ClientCommand command) {
            this.command = command;
        }

        @Override
        public int run(CommandContext<SuggestionContext> context) throws CommandSyntaxException {
            // Reached only when brigadier executes the node directly (not via the
            // ClientPacketListenerMixin interception). The mixin path supplies the real
            // ParseResults; here we report that the command requires local execution.
            return 0;
        }
    }
}
