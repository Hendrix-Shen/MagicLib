/*
 * This file is part of the TweakerMore project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2023  Fallen_Breath and contributors
 *
 * TweakerMore is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * TweakerMore is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with TweakerMore.  If not, see <https://www.gnu.org/licenses/>.
 */

package top.hendrixshen.magiclib.mixin.malilib.panel.dropDownListRedraw;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;

// CHECKSTYLE.OFF: ImportOrder
//#if MC >= 12111
//$$ import fi.dy.masa.malilib.render.GuiContext;
//#endif
// CHECKSTYLE.ON: ImportOrder

// CHECKSTYLE.OFF: ImportOrder
//#if MC >= 12111
//#elseif MC > 11904
//$$ import net.minecraft.client.gui.GuiGraphics;
//#elseif MC > 11502
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
// CHECKSTYLE.ON: ImportOrder

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import top.hendrixshen.magiclib.impl.malilib.config.gui.MagicConfigGui;
import top.hendrixshen.magiclib.mixin.malilib.accessor.WidgetListConfigOptionsAccessor;
import top.hendrixshen.magiclib.util.MiscUtil;

/**
 * Reference to <a href="https://github.com/Fallen-Breath/tweakermore/blob/10e1a937aadcefb1f2d9d9bab8badc873d4a5b3d/src/main/java/me/fallenbreath/tweakermore/mixins/core/gui/panel/dropDownListRedraw/WidgetListBaseMixin.java">TweakerMore</a>.
 */
@Mixin(value = WidgetListBase.class, remap = false)
public abstract class WidgetListBaseMixin<TYPE, WIDGET extends WidgetListEntryBase<TYPE>> {
    // To make sure it only once gets rendered.
    @Unique
    private boolean magiclib$shouldRenderMagicConfigGuiDropDownList = false;

    @SuppressWarnings("ConstantConditions")
    @Unique
    private boolean magiclib$isMagicConfigGui() {
        if (MiscUtil.cast(this) instanceof WidgetListConfigOptions) {
            GuiConfigsBase guiConfig = ((WidgetListConfigOptionsAccessor) this).magiclib$getParent();
            return guiConfig instanceof MagicConfigGui;
        }

        return false;
    }

    @Unique
    private void magiclib$drawMagicConfigGuiDropDownListAgain(
            // CHECKSTYLE.OFF: NoWhitespaceBefore
            // CHECKSTYLE.OFF: SeparatorWrap
            //#if MC >= 12111
            //$$ GuiContext poseStackOrGuiGraphics,
            //#elseif MC > 11904
            //$$ GuiGraphics poseStackOrGuiGraphics,
            //#elseif MC > 11502
            PoseStack poseStackOrGuiGraphics,
            //#endif
            int mouseX,
            int mouseY
            // CHECKSTYLE.ON: SeparatorWrap
            // CHECKSTYLE.ON: NoWhitespaceBefore
    ) {
        if (this.magiclib$isMagicConfigGui() && this.magiclib$shouldRenderMagicConfigGuiDropDownList) {
            GuiConfigsBase guiConfig = ((WidgetListConfigOptionsAccessor) this).magiclib$getParent();

            // Render it again to make sure it's on the top but below hovering widgets.
            ((MagicConfigGui) guiConfig).renderDropDownList(
                    // CHECKSTYLE.OFF: NoWhitespaceBefore
                    // CHECKSTYLE.OFF: SeparatorWrap
                    //#if MC > 11600
                    poseStackOrGuiGraphics,
                    //#endif
                    mouseX,
                    mouseY
                    // CHECKSTYLE.ON: SeparatorWrap
                    // CHECKSTYLE.ON: NoWhitespaceBefore
            );

            this.magiclib$shouldRenderMagicConfigGuiDropDownList = false;
        }
    }

    @Inject(method = "drawContents", at = @At("HEAD"))
    private void drawMagicConfigGuiDropDownListSetFlag(CallbackInfo ci) {
        this.magiclib$shouldRenderMagicConfigGuiDropDownList = true;
    }

    //#if MC < 11904
    @Inject(
            method = "drawContents",
            at = @At(
                    // CHECKSTYLE.OFF: NoWhitespaceBefore
                    // CHECKSTYLE.OFF: SeparatorWrap
                    value = "INVOKE",
                    //#if MC > 11502
                    target = "Lfi/dy/masa/malilib/gui/widgets/WidgetBase;postRenderHovered(IIZLcom/mojang/blaze3d/vertex/PoseStack;)V"
                    //#if FABRIC_LIKE
                    , remap = true
                    //#endif
                    //#else
                    //$$ target = "Lfi/dy/masa/malilib/gui/widgets/WidgetBase;postRenderHovered(IIZ)V"
                    //#endif
                    // CHECKSTYLE.ON: SeparatorWrap
                    // CHECKSTYLE.ON: NoWhitespaceBefore
            )
    )
    private void drawMagicConfigGuiDropDownListAgainBeforeHover(
            //#if MC > 11502
            PoseStack poseStack,
            //#endif
            int mouseX,
            int mouseY,
            float partialTicks,
            CallbackInfo ci
    ) {
        this.magiclib$drawMagicConfigGuiDropDownListAgain(
                //#if MC > 11502
                poseStack,
                //#endif
                mouseX,
                mouseY
        );
    }
    //#endif

    @Inject(method = "drawContents", at = @At("TAIL"))
    private void drawMagicConfigGuiDropDownListAgainAfterHover(
            //#if MC >= 12111
            //$$ GuiContext poseStackOrGuiGraphics,
            //#elseif MC > 11904
            //$$ GuiGraphics poseStackOrGuiGraphics,
            //#elseif MC > 11502
            PoseStack poseStackOrGuiGraphics,
            //#endif
            //#if MC < 26.4
            int mouseX,
            int mouseY,
            float partialTicks,
            //#endif
            CallbackInfo ci
    ) {
        this.magiclib$drawMagicConfigGuiDropDownListAgain(
                //#if MC > 11502
                poseStackOrGuiGraphics,
                //#endif
                //#if MC >= 26.4
                //$$ poseStackOrGuiGraphics.mouseX(),
                //$$ poseStackOrGuiGraphics.mouseY()
                //#else
                mouseX,
                mouseY
                //#endif
        );
    }
}
