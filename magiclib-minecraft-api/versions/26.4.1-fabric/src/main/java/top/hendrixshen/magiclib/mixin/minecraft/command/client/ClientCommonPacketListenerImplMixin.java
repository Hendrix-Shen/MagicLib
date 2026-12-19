package top.hendrixshen.magiclib.mixin.minecraft.command.client;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import top.hendrixshen.magiclib.impl.command.client.ClientCommandInternals;
import top.hendrixshen.magiclib.mixin.minecraft.accessor.CommandBoxAccessor;

/**
 * Merges registered client commands into the server suggestion tree.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) [dummy]</li>
 * <li>mc26.4+        : subproject 26.4.1 &lt;--------</li>
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "handleCommands", at = @At("RETURN"))
    private void onHandleCommands(ClientboundCommandsPacket packet, CallbackInfo ci) {
        if ((Object) this instanceof ClientPacketListener listener) {
            CommandBoxAccessor<?> commandBox = (CommandBoxAccessor<?>) listener.commandSuggestions();
            ClientCommandInternals.addCommands((CommandDispatcher) commandBox.magiclib$getDispatcher());
        }
    }
}
