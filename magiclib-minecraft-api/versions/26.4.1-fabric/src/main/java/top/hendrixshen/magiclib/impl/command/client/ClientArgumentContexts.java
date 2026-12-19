package top.hendrixshen.magiclib.impl.command.client;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.concurrent.CompletableFuture;

/**
 * Supplies the client context for vanilla command arguments.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) [dummy]</li>
 * <li>mc26.4+        : subproject 26.4.1 &lt;--------</li>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ClientArgumentContexts {
    public static ParseContext parse(StringReader reader) throws CommandSyntaxException {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();

        if (listener == null) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
        }

        return listener.getSuggestionsProvider();
    }

    @SuppressWarnings("unchecked")
    public static CompletableFuture<Suggestions> suggest(
            SerializableArgument<?> argument,
            CommandContext<?> context,
            SuggestionsBuilder builder
    ) {
        CommandContext<SuggestionContext> suggestionContext = (CommandContext<SuggestionContext>) context;

        if (!(context.getSource() instanceof SuggestionContext)) {
            ClientPacketListener listener = Minecraft.getInstance().getConnection();

            if (listener == null) {
                return Suggestions.empty();
            }

            suggestionContext = suggestionContext.copyFor(listener.getSuggestionsProvider());
        }

        try {
            return argument.listSuggestions(suggestionContext, builder);
        } catch (CommandSyntaxException ignored) {
            return Suggestions.empty();
        }
    }
}
