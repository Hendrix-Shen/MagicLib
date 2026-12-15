package top.hendrixshen.magiclib.mixin.dev.accessor;

// CHECKSTYLE.OFF: ImportOrder
//#if MC > 11701
//$$ import org.slf4j.Logger;
//#else
import org.apache.logging.log4j.Logger;
//#endif
// CHECKSTYLE.ON: ImportOrder

//#if MC >= 26.4
//$$ import net.minecraft.util.Util;
//#else
import net.minecraft.Util;
//#endif

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Util.class)
public interface UtilAccessor {
    @Accessor("LOGGER")
    static Logger magiclib$getLogger() {
        throw new AssertionError();
    }
}
