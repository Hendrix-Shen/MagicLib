package top.hendrixshen.magiclib.mixin.minecraft.command.client;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.multiplayer.ClientPacketListener;

// CHECKSTYLE.OFF: ImportOrder
//#if MC >= 1.21.6
//$$ import net.minecraft.client.multiplayer.ClientSuggestionProvider;
//#else
import net.minecraft.commands.SharedSuggestionProvider;
//#endif
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
// CHECKSTYLE.ON: ImportOrder

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) &lt;--------</li>
 * <li>mc26.4+       : subproject 26.4.1</li>
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    //#if MC > 1.21.5
    //$$ @Shadow
    //$$ private CommandDispatcher<ClientSuggestionProvider> commands;
    //#else
    @Shadow
    private CommandDispatcher<SharedSuggestionProvider> commands;
    //#endif

    //#if MC >= 1.19.3
    //$$ @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    //$$ private void onSendCommand(String string, CallbackInfo ci) {
    //$$     if (ClientCommandInternals.executeCommand(string)) {
    //$$         ci.cancel();
    //$$     }
    //$$ }
    //$$
    //$$ @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
    //$$ private void onSendChat(String string, CallbackInfo ci) {
    //$$     if (ClientCommandInternals.executeChatMessage(string)) {
    //$$         ci.cancel();
    //$$     }
    //$$ }
    //#endif

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "handleCommands", at = @At("RETURN"))
    private void onHandleCommands(ClientboundCommandsPacket packet, CallbackInfo ci) {
        ClientCommandInternals.addCommands((CommandDispatcher) this.commands);
    }
}
