package top.hendrixshen.magiclib.mixin.minecraft.accessor;

import com.mojang.renderpearl.backend.api.GpuDeviceBackend;
import com.mojang.renderpearl.frontend.FrontendGpuDevice;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accesses the frontend GPU device backend.
 *
 * <p>
 * Preprocessor version guide.
 *
 * <li>mc1.14 ~ mc26.3: subproject 1.16.5 (main project) [dummy]</li>
 * <li>mc26.4+        : subproject 26.4.1 &lt;--------</li>
 */
@Mixin(value = FrontendGpuDevice.class, remap = false)
public interface FrontendGpuDeviceAccessor {
    @Accessor("backend")
    GpuDeviceBackend magiclib$getBackend();
}
