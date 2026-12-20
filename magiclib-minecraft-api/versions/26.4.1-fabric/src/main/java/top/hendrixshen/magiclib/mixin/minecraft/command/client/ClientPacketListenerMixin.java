package top.hendrixshen.magiclib.mixin.minecraft.command.client;

import net.minecraft.client.multiplayer.ClientPacketListener;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import top.hendrixshen.magiclib.impl.command.client.ClientCommandInternals;

/**
 * Intercepts outgoing chat and commands.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project)</li>
 * <li>mc26.4+        : subproject 26.4.1 &lt;--------</li>
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void onSendCommand(String string, CallbackInfo ci) {
        if (ClientCommandInternals.executeCommand(string)) {
            ci.cancel();
        }
    }

    @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
    private void onSendChat(String string, CallbackInfo ci) {
        if (ClientCommandInternals.executeChatMessage(string)) {
            ci.cancel();
        }
    }
}
