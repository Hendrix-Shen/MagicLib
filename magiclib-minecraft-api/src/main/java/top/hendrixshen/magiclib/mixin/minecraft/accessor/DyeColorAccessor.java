package top.hendrixshen.magiclib.mixin.minecraft.accessor;

import net.minecraft.world.item.DyeColor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accesses the legacy dye text color.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) &lt;--------</li>
 * <li>mc26.4+        : subproject 26.4.1 [dummy]</li>
 */
@Mixin(DyeColor.class)
public interface DyeColorAccessor {
    @Accessor("textColor")
    int magiclib$getTextColor();
}
