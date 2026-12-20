package top.hendrixshen.magiclib.api.command.client.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

import top.hendrixshen.magiclib.api.command.client.ClientCommandSource;
import top.hendrixshen.magiclib.impl.command.client.ClientArgumentContexts;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/**
 * The client-side counterpart of {@link net.minecraft.commands.arguments.blocks.BlockPredicateArgument}.
 *
 * <p>Delegates parsing and suggestions to vanilla and exposes the result as a plain {@link Predicate}.</p>
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc1.18: subproject 1.16.5 (main project)</li>
 * <li>mc1.19 ~ mc26.3: subproject 1.19.2</li>
 * <li>mc26.4+        : subproject 26.4.1        &lt;--------</li>
 */
public class ClientBlockPredicateArgument implements ArgumentType<BlockPredicateArgument.Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stone", "minecraft:stone", "stone[foo=bar]", "#stone", "#stone[foo=bar]{baz=nbt}");
    private final BlockPredicateArgument delegate;

    private ClientBlockPredicateArgument(BlockPredicateArgument delegate) {
        this.delegate = delegate;
    }

    /**
     * Creates a block predicate argument.
     *
     * @param buildContext the command build context (retained for compatibility; unused since MC 26.4)
     * @return the argument
     */
    public static ClientBlockPredicateArgument blockPredicate(CommandBuildContext buildContext) {
        return new ClientBlockPredicateArgument(BlockPredicateArgument.INSTANCE);
    }

    /**
     * Gets the block predicate from the context.
     *
     * @param context the command context
     * @param name    the argument name
     * @return the block predicate
     */
    public static Predicate<BlockInWorld> getBlockPredicate(CommandContext<ClientCommandSource> context, String name) {
        return context.getArgument(name, BlockPredicateArgument.Result.class);
    }

    @Override
    public BlockPredicateArgument.Result parse(StringReader stringReader) throws CommandSyntaxException {
        return this.delegate.parse(stringReader, ClientArgumentContexts.parse(stringReader));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ClientArgumentContexts.suggest(this.delegate, context, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return ClientBlockPredicateArgument.EXAMPLES;
    }
}
