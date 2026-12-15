package top.hendrixshen.magiclib.impl.malilib.config.gui;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.interfaces.IDialogHandler;
import fi.dy.masa.malilib.render.RenderUtils;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

// CHECKSTYLE.OFF: ImportOrder
//#if MC < 12109
import org.lwjgl.glfw.GLFW;
//#endif

//#if MC >= 26.1
//$$ import org.jetbrains.annotations.NotNull;
//#endif

//#if MC >= 12111
//$$ import fi.dy.masa.malilib.render.GuiContext;
//#endif
// CHECKSTYLE.ON: ImportOrder

import net.minecraft.client.gui.screens.Screen;

// CHECKSTYLE.OFF: ImportOrder
//#if MC >= 26.1
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//#elseif MC > 11904
//$$ import net.minecraft.client.gui.GuiGraphics;
//#elseif MC > 11502
import com.mojang.blaze3d.vertex.PoseStack;
//#endif

//#if MC >= 12109
//$$ import net.minecraft.client.input.KeyEvent;
//#endif

//#if MC < 11700
import net.minecraft.client.Minecraft;
//#endif
// CHECKSTYLE.ON: ImportOrder

import top.hendrixshen.magiclib.api.i18n.I18n;
import top.hendrixshen.magiclib.api.malilib.config.option.ConfigVec3iTuple;
import top.hendrixshen.magiclib.impl.malilib.config.gui.widget.WidgetVec3iTupleEdit;

public class GuiVec3iTupleEdit extends GuiBase {
    @Getter
    protected final ConfigVec3iTuple config;
    protected final MagicConfigGui configGui;
    protected int dialogWidth;
    protected int dialogHeight;
    protected int dialogLeft;
    protected int dialogTop;
    @Nullable
    protected final IDialogHandler dialogHandler;
    protected WidgetVec3iTupleEdit widget;

    public GuiVec3iTupleEdit(ConfigVec3iTuple config, MagicConfigGui configGui, @Nullable IDialogHandler dialogHandler, Screen parent) {
        this.config = config;
        this.configGui = configGui;
        this.dialogHandler = dialogHandler;
        this.title = I18n.tr("magiclib.config.gui.title.vec3i_tuple_edit", config.getName());

        if (this.dialogHandler == null) {
            this.setParent(parent);
        }
    }

    protected void setWidthAndHeight() {
        this.dialogWidth = 300;
        this.dialogHeight = 70;
    }

    protected void centerOnScreen() {
        if (this.getParent() != null) {
            this.dialogLeft = this.getParent().width / 2 - this.dialogWidth / 2;
            this.dialogTop = this.getParent().height / 2 - this.dialogHeight / 2;
        } else {
            this.dialogLeft = 20;
            this.dialogTop = 20;
        }
    }

    protected void reCreateWidget() {
        this.widget = this.createListWidget();
        this.clearWidgets();
        this.addWidget(this.widget);
    }

    //#if MC > 11605
    //$$ @Override
    //$$ public void initGui() {
    //$$     this.setWidthAndHeight();
    //$$     this.centerOnScreen();
    //$$     super.initGui();
    //$$     this.reCreateWidget();
    //$$ }
    //#else
    @Override
    public void init(Minecraft mc, int width, int height) {
        if (this.getParent() != null) {
            this.getParent().init(mc, width, height);
        }

        super.init(mc, width, height);
        this.setWidthAndHeight();
        this.centerOnScreen();
        this.initGui();
        this.reCreateWidget();
    }
    //#endif

    protected WidgetVec3iTupleEdit createListWidget() {
        return new WidgetVec3iTupleEdit(this.dialogLeft + 10, this.dialogTop + 20,
                this.dialogWidth - 14, this.dialogHeight - 30,
                this.config.getFirstVec3i(), this.config.getDefaultFirstVec3iValue(),
                this.config.getSecondVec3i(), this.config.getDefaultSecondVec3iValue(),
                (firstVec3i, secondVec3i) -> {
                    this.config.setFirstVec3i(firstVec3i);
                    this.config.setSecondVec3i(secondVec3i);
                });
    }

    @Override
    public void removed() {
        if (this.widget.wasConfigModified()) {
            this.widget.applyNewValueToConfig();
            ConfigManager.getInstance().onConfigsChanged(this.configGui.getModId());
        }

        super.removed();
    }

    //#if MC >= 26.4
    //$$ @Override
    //$$ public void extractRenderState(@NotNull GuiGraphicsExtractor extractor) {
    //$$     if (this.getParent() != null) {
    //$$         this.getParent().extractRenderState(extractor);
    //$$     }
    //$$
    //$$     super.extractRenderState(extractor);
    //$$ }
    //#elseif MC >= 26.1
    //$$ @Override
    //$$ public void extractRenderState(@NotNull GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTicks) {
    //$$     if (this.getParent() != null) {
    //$$         this.getParent().extractRenderState(extractor, mouseX, mouseY, partialTicks);
    //$$     }
    //$$
    //$$     super.extractRenderState(extractor, mouseX, mouseY, partialTicks);
    //$$ }
    //#else
    @Override
    public void render(
            //#if MC > 11904
            //$$ GuiGraphics poseStackOrGuiGraphics,
            //#elseif MC > 11502
            PoseStack poseStackOrGuiGraphics,
            //#endif
            int mouseX,
            int mouseY,
            float partialTicks
    ) {
        if (this.getParent() != null) {
            this.getParent().render(
                    //#if MC > 11502
                    poseStackOrGuiGraphics,
                    //#endif
                    mouseX,
                    mouseY,
                    partialTicks
            );
        }

        super.render(
                //#if MC > 11502
                poseStackOrGuiGraphics,
                //#endif
                mouseX,
                mouseY,
                partialTicks
        );
    }
    //#endif

    @Override
    protected void drawScreenBackground(
            //#if MC >= 26.4
            //$$ GuiContext guiGraphics
            //#else
            //#if MC >= 12111
            //$$ GuiContext guiGraphics,
            //#elseif MC > 12006
            //$$ GuiGraphics guiGraphics,
            //#endif
            int mouseX,
            int mouseY
            //#endif
    ) {
        RenderUtils.drawOutlinedBox(
                //#if MC >= 12106
                //$$ guiGraphics,
                //#endif
                this.dialogLeft,
                this.dialogTop,
                this.dialogWidth,
                this.dialogHeight,
                0xFF000000,
                0xFF999999
        );
    }

    @Override
    protected void drawTitle(
            //#if MC >= 26.4
            //$$ GuiContext poseStackOrGuiGraphics
            //#else
            //#if MC >= 12111
            //$$ GuiContext poseStackOrGuiGraphics,
            //#elseif MC > 11904
            //$$ GuiGraphics poseStackOrGuiGraphics,
            //#elseif MC > 11502
            PoseStack poseStackOrGuiGraphics,
            //#endif
            int mouseX,
            int mouseY,
            float partialTicks
            //#endif
    ) {
        this.drawStringWithShadow(
                //#if MC > 11502
                poseStackOrGuiGraphics,
                //#endif
                this.title,
                this.dialogLeft + 10,
                this.dialogTop + 6,
                -1
        );
    }

    @Override
    public boolean onKeyTyped(
            //#if MC >= 12109
            //$$ KeyEvent input
            //#else
            int keyCode,
            int scanCode,
            int modifiers
            //#endif
    ) {
        if (
                //#if MC >= 1.21.9
                //$$ input.isEscape()
                //#else
                keyCode == GLFW.GLFW_KEY_ESCAPE
                //#endif
                        && this.dialogHandler != null
        ) {
            this.dialogHandler.closeDialog();
            return true;
        } else {
            return super.onKeyTyped(
                    //#if MC >= 12109
                    //$$ input
                    //#else
                    keyCode,
                    scanCode,
                    modifiers
                    //#endif
            );
        }
    }
}
