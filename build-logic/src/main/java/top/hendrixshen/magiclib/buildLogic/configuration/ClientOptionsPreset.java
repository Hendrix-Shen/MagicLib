package top.hendrixshen.magiclib.buildLogic.configuration;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class ClientOptionsPreset {
    private ClientOptionsPreset() {
    }

    static void write(Path runDir, int minecraftVersion) {
        List<String> lines = new ArrayList<>(List.of(
                "autoJump:false",
                "enableVsync:false",
                "forceUnicodeFont:true",
                "fov:1.0"));

        if (minecraftVersion < 1_19_00) {
            lines.add("gamma:16.0");
        }

        lines.addAll(List.of(
                "guiScale:3",
                "lang:" + Locale.getDefault().toString().toLowerCase(Locale.ROOT),
                "maxFps:260",
                "renderDistance:10",
                "soundCategory_master:0.0"));

        try {
            Files.createDirectories(runDir.resolve("configs"));
            Files.write(runDir.resolve("options.txt"), lines, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (FileAlreadyExistsException ignored) {
            // Keep the user's existing options, including on concurrent launches.
        } catch (IOException ignored) {
            // The preset is optional and must not prevent Minecraft from starting.
        }
    }
}
