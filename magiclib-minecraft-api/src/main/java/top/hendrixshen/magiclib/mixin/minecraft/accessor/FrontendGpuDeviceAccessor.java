package top.hendrixshen.magiclib.mixin.minecraft.accessor;

import org.spongepowered.asm.mixin.Mixin;

import top.hendrixshen.magiclib.api.preprocess.DummyClass;

/**
 * Accesses the frontend GPU device backend.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) [dummy] &lt;--------</li>
 * <li>mc26.4+        : subproject 26.4.1</li>
 */
@Mixin(DummyClass.class)
public interface FrontendGpuDeviceAccessor {
}
