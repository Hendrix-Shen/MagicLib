package top.hendrixshen.magiclib.impl.malilib.config.gui.widget;

import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOptionBase;
import lombok.AllArgsConstructor;

// CHECKSTYLE.OFF: ImportOrder
//#if MC < 26.4
import fi.dy.masa.malilib.render.RenderUtils;
//#endif
//#if MC >= 12111
//$$ import fi.dy.masa.malilib.render.GuiContext;
//#endif
// CHECKSTYLE.ON: ImportOrder

import net.minecraft.core.Vec3i;

// CHECKSTYLE.OFF: ImportOrder
//#if MC >= 12109
//$$ import net.minecraft.client.input.CharacterEvent;
//$$ import net.minecraft.client.input.KeyEvent;
//$$ import net.minecraft.client.input.MouseButtonEvent;
//#endif

//#if MC >= 12111
//#elseif MC > 11904
//$$ import net.minecraft.client.gui.GuiGraphics;
//#elseif MC > 11502
import com.mojang.blaze3d.vertex.PoseStack;
//#endif
// CHECKSTYLE.ON: ImportOrder

import top.hendrixshen.magiclib.api.malilib.config.option.ConfigVec3iList;
import top.hendrixshen.magiclib.impl.malilib.config.gui.button.ListEditEntryButtonType;

import java.util.Collections;
import java.util.List;

public class WidgetVec3iListEditEntry extends WidgetConfigOptionBase<Vec3i> {
    protected final WidgetListVec3iListEdit parent;
    protected final Vec3i defaultValue;
    protected Vec3i initialValue;
    protected Vec3i lastAppliedValue;
    protected final int listIndex;
    protected final boolean isOdd;
    protected final WidgetVec3iEntry vec3iEntry;

    public WidgetVec3iListEditEntry(int x, int y, int width, int height, int listIndex, boolean isOdd, Vec3i initialValue, Vec3i defaultValue, WidgetListVec3iListEdit parent) {
        super(x, y, width, height, parent, initialValue, listIndex);
        this.listIndex = listIndex;
        this.isOdd = isOdd;
        this.defaultValue = defaultValue;
        this.initialValue = initialValue;
        this.lastAppliedValue = initialValue;
        this.parent = parent;
        y += 1;
        int iy = y + 3;

        if (!this.isDummy()) {
            this.addLabel(x + 2, y, 20, 20, 0xC0C0C0C0, String.format("%3d:", listIndex + 1));
            x += 20;
            int vec3iWidth = width - 120;
            this.vec3iEntry = new WidgetVec3iEntry(x, y, vec3iWidth, height, initialValue, defaultValue);
            this.vec3iEntry.getTextFields().forEach(this.parent::addTextField);
            x += vec3iWidth + 2;
            this.addListActionButton(x, iy, ListEditEntryButtonType.ADD);
            x += 18;
            this.addListActionButton(x, iy, ListEditEntryButtonType.REMOVE);
            x += 18;

            if (this.canBeMoved(true)) {
                this.addListActionButton(x, iy, ListEditEntryButtonType.MOVE_DOWN);
            }

            x += 18;

            if (this.canBeMoved(false)) {
                this.addListActionButton(x, iy, ListEditEntryButtonType.MOVE_UP);
            }
        } else {
            this.vec3iEntry = null;
            this.addListActionButton(x, y + 3, ListEditEntryButtonType.ADD);
        }
    }

    protected boolean isDummy() {
        return this.listIndex < 0;
    }

    protected void addListActionButton(int x, int y, ListEditEntryButtonType type) {
        ButtonGeneric button = new ButtonGeneric(x, y, type.getIcon(), type.getDisplayName());
        ListenerListActions listener = new ListenerListActions(type, this);
        this.addButton(button, listener);
    }

    @Override
    protected GuiTextFieldGeneric createTextField(int x, int y, int width, int height) {
        return null;
    }

    @Override
    public boolean wasConfigModified() {
        if (this.isDummy()) {
            return false;
        }

        return this.vec3iEntry.wasConfigModified();
    }

    // We don't use the textField of the super, so we need to override it here.
    @Override
    public boolean hasPendingModifications() {
        if (this.isDummy()) {
            return false;
        }

        return !this.vec3iEntry.getVec3iValue().equals(this.vec3iEntry.lastAppliedValue);
    }

    @Override
    public void applyNewValueToConfig() {
        if (!this.isDummy()) {
            ConfigVec3iList config = this.parent.getParent().getConfig();
            List<Vec3i> list = config.getVec3iList();
            Vec3i newValue = this.vec3iEntry.getVec3iValue();

            if (list.size() > this.listIndex) {
                list.set(this.listIndex, newValue);
                this.vec3iEntry.lastAppliedValue = newValue;
            }
        }
    }

    private void insertEntryBefore() {
        List<Vec3i> list = this.parent.getParent().getConfig().getVec3iList();
        int size = list.size();
        int index = this.listIndex < 0 ? size : (Math.min(this.listIndex, size));
        list.add(index, Vec3i.ZERO);
        this.parent.refreshEntries();
        this.parent.markConfigsModified();
    }

    private void removeEntry() {
        List<Vec3i> list = this.parent.getParent().getConfig().getVec3iList();
        int size = list.size();

        if (this.listIndex >= 0 && this.listIndex < size) {
            list.remove(this.listIndex);
            this.parent.refreshEntries();
            this.parent.markConfigsModified();
        }
    }

    private void moveEntry(boolean down) {
        List<Vec3i> list = this.parent.getParent().getConfig().getVec3iList();
        int size = list.size();

        if (this.listIndex >= 0 && this.listIndex < size) {
            int index1 = this.listIndex;
            int index2 = -1;

            if (down && this.listIndex < size - 1) {
                index2 = index1 + 1;
            } else if (!down && this.listIndex > 0) {
                index2 = index1 - 1;
            }

            if (index2 >= 0) {
                this.parent.markConfigsModified();
                this.parent.applyPendingModifications();
                Collections.swap(list, index1, index2);
                this.parent.refreshEntries();
            }
        }
    }

    private boolean canBeMoved(boolean down) {
        int size = this.parent.getParent().getConfig().getVec3iList().size();
        return this.listIndex >= 0 && this.listIndex < size && (down && this.listIndex < size - 1 || !down && this.listIndex > 0);
    }

    @Override
    //#if MC >= 26.4
    //$$ public void render(GuiContext guiContext, boolean selected) {
    //$$     guiContext.drawRect(this.x, this.y, this.width, this.height, this.isOdd ? 0x20FFFFFF : 0x30FFFFFF);
    //$$
    //$$     if (this.vec3iEntry != null) {
    //$$         this.vec3iEntry.render(guiContext, selected);
    //$$     }
    //$$
    //$$     super.render(guiContext, selected);
    //$$ }
    //#elseif MC >= 12106
    //$$ public void render(
    //$$         //#if MC >= 12111
    //$$         //$$ GuiContext guiGraphics,
    //$$         //#else
    //$$         GuiGraphics guiGraphics,
    //$$         //#endif
    //$$         int mouseX,
    //$$         int mouseY,
    //$$         boolean selected
    //$$ ) {
    //$$     if (this.isOdd) {
    //$$         RenderUtils.drawRect(guiGraphics, this.x, this.y, this.width, this.height, 0x20FFFFFF);
    //$$     } else {
    //$$         RenderUtils.drawRect(guiGraphics, this.x, this.y, this.width, this.height, 0x30FFFFFF);
    //$$     }
    //$$
    //$$     this.drawSubWidgets(guiGraphics, mouseX, mouseY);
    //$$
    //$$     if (this.vec3iEntry != null) {
    //$$         this.vec3iEntry.render(guiGraphics, mouseX, mouseY, selected);
    //$$     }
    //$$
    //$$     super.render(guiGraphics, mouseX, mouseY, selected);
    //$$ }
    //#else
    public void render(
            // CHECKSTYLE.OFF: NoWhitespaceBefore
            // CHECKSTYLE.OFF: SeparatorWrap
            int mouseX,
            int mouseY,
            boolean selected
            //#if MC > 11904
            //$$ , GuiGraphics poseStackOrGuiGraphics
            //#elseif MC > 11502
            , PoseStack poseStackOrGuiGraphics
            //#endif
            // CHECKSTYLE.ON: SeparatorWrap
            // CHECKSTYLE.ON: NoWhitespaceBefore
    ) {
        RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);

        if (this.isOdd) {
            RenderUtils.drawRect(this.x, this.y, this.width, this.height, 0x20FFFFFF);
        } else {
            RenderUtils.drawRect(this.x, this.y, this.width, this.height, 0x30FFFFFF);
        }

        this.drawSubWidgets(
                // CHECKSTYLE.OFF: NoWhitespaceBefore
                // CHECKSTYLE.OFF: SeparatorWrap
                mouseX,
                mouseY
                //#if MC > 11502
                , poseStackOrGuiGraphics
                //#endif
                // CHECKSTYLE.ON: SeparatorWrap
                // CHECKSTYLE.ON: NoWhitespaceBefore
        );

        if (this.vec3iEntry != null) {
            this.vec3iEntry.render(
                    // CHECKSTYLE.OFF: NoWhitespaceBefore
                    // CHECKSTYLE.OFF: SeparatorWrap
                    mouseX,
                    mouseY,
                    selected
                    //#if MC > 11502
                    , poseStackOrGuiGraphics
                    //#endif
                    // CHECKSTYLE.ON: SeparatorWrap
                    // CHECKSTYLE.ON: NoWhitespaceBefore
            );
        }

        super.render(
                // CHECKSTYLE.OFF: NoWhitespaceBefore
                // CHECKSTYLE.OFF: SeparatorWrap
                mouseX,
                mouseY,
                selected
                //#if MC > 11502
                , poseStackOrGuiGraphics
                //#endif
                // CHECKSTYLE.ON: SeparatorWrap
                // CHECKSTYLE.ON: NoWhitespaceBefore
        );
    }
    //#endif

    @Override
    protected boolean onMouseClickedImpl(
            //#if MC >= 12109
            //$$ MouseButtonEvent click,
            //$$ boolean doubleClick
            //#else
            int mouseX,
            int mouseY,
            int mouseButton
            //#endif
    ) {
        if (super.onMouseClickedImpl(
                //#if MC >= 12109
                //$$ click,
                //$$ doubleClick
                //#else
                mouseX,
                mouseY,
                mouseButton
                //#endif
        )) {
            return true;
        }

        if (this.vec3iEntry == null) {
            return false;
        }

        return this.vec3iEntry.onMouseClickedImpl(
                //#if MC >= 12109
                //$$ click,
                //$$ doubleClick
                //#else
                mouseX,
                mouseY,
                mouseButton
                //#endif
        );
    }

    @Override
    public boolean onKeyTypedImpl(
            //#if MC >= 12109
            //$$ KeyEvent input
            //#else
            int keyCode,
            int scanCode,
            int modifiers
            //#endif
    ) {
        if (this.vec3iEntry == null) {
            return false;
        }

        return this.vec3iEntry.onKeyTypedImpl(
                //#if MC >= 12109
                //$$ input
                //#else
                keyCode,
                scanCode,
                modifiers
                //#endif
        );
    }

    @Override
    protected boolean onCharTypedImpl(
            //#if MC >= 12109
            //$$ CharacterEvent input
            //#else
            char charIn,
            int modifiers
            //#endif
    ) {
        if (this.vec3iEntry == null) {
            return false;
        }

        return this.vec3iEntry.onCharTypedImpl(
                //#if MC >= 12109
                //$$ input
                //#else
                charIn,
                modifiers
                //#endif
        );
    }

    @AllArgsConstructor
    private static class ListenerListActions implements IButtonActionListener {
        private final ListEditEntryButtonType type;
        private final WidgetVec3iListEditEntry parent;

        public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
            if (this.type == ListEditEntryButtonType.ADD) {
                this.parent.insertEntryBefore();
            } else if (this.type == ListEditEntryButtonType.REMOVE) {
                this.parent.removeEntry();
            } else {
                this.parent.moveEntry(this.type == ListEditEntryButtonType.MOVE_DOWN);
            }
        }
    }

    protected static class WidgetVec3iEntry extends WidgetVec3iEdit {
        public WidgetVec3iEntry(int x, int y, int width, int height, Vec3i initialValue, Vec3i defaultValue) {
            super(x, y, width, height, initialValue, defaultValue, null);
        }
    }
}
