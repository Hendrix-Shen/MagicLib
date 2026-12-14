package top.hendrixshen.magiclib.malilib.impl;

import fi.dy.masa.malilib.config.gui.ConfigOptionChangeListenerKeybind;
import fi.dy.masa.malilib.config.options.ConfigBooleanHotkeyed;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ConfigButtonKeybind;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
//#if MC >= 26.4
//$$ import fi.dy.masa.malilib.util.input.ScanCodes;
//#endif
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@Deprecated
@ApiStatus.ScheduledForRemoval
@Environment(EnvType.CLIENT)
public class HotkeyedBooleanResetListener extends ConfigOptionChangeListenerKeybind {
    private final ConfigBooleanHotkeyed config;
    private final ButtonGeneric booleanButton;

    public HotkeyedBooleanResetListener(@NotNull ConfigBooleanHotkeyed config, ButtonGeneric booleanButton, ConfigButtonKeybind hotkeyButton, ButtonGeneric resetButton, IKeybindConfigGui host) {
        super(config.getKeybind(), hotkeyButton, resetButton, host);
        this.config = config;
        this.booleanButton = booleanButton;
    }

    //#if MC >= 26.4
    //$$ @Override
    //$$ public boolean handleAction(ButtonBase button, int mouseButton) {
    //$$     if (mouseButton != ScanCodes.OFFSET_MOUSE_LEFT) {
    //$$         return false;
    //$$     }
    //$$
    //$$     this.config.resetToDefault();
    //$$     return super.handleAction(button, mouseButton);
    //$$ }
    //#else
    @Override
    //#endif
    public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
        //#if MC >= 26.4
        //$$ this.handleAction(button, mouseButton);
        //#else
        this.config.resetToDefault();
        super.actionPerformedWithButton(button, mouseButton);
        //#endif
    }

    @Override
    public void updateButtons() {
        this.booleanButton.updateDisplayString();
        super.updateButtons();
    }
}
