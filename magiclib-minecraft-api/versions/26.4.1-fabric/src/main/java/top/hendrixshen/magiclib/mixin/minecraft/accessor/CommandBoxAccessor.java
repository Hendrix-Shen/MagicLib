package top.hendrixshen.magiclib.mixin.minecraft.accessor;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accesses the command box dispatcher.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) [dummy]</li>
 * <li>mc26.4+        : subproject 26.4.1 &lt;--------</li>
 */
@Mixin(CommandBox.class)
public interface CommandBoxAccessor<C extends ParseContext> {
    @Accessor("dispatcher")
    CommandDispatcher<C> magiclib$getDispatcher();
}
