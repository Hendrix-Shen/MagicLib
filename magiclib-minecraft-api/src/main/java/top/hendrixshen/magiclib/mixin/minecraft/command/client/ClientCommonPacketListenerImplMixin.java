package top.hendrixshen.magiclib.mixin.minecraft.command.client;

import org.spongepowered.asm.mixin.Mixin;

import top.hendrixshen.magiclib.api.preprocess.DummyClass;

/**
 * Merges registered client commands into the server suggestion tree.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) [dummy] &lt;--------</li>
 * <li>mc26.4+        : subproject 26.4.1</li>
 */
@Mixin(DummyClass.class)
public abstract class ClientCommonPacketListenerImplMixin {
}
