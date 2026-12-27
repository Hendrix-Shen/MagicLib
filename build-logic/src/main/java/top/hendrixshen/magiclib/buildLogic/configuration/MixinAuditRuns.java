package top.hendrixshen.magiclib.buildLogic.configuration;

import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.artifacts.component.ComponentIdentifier;
import org.gradle.api.artifacts.component.ModuleComponentIdentifier;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.FileCollection;
import org.gradle.api.plugins.JavaPlugin;

import net.fabricmc.loom.api.LoomGradleExtensionAPI;
import net.fabricmc.loom.configuration.ide.RunConfigSettings;
import net.fabricmc.loom.task.LoomTasks;
import net.fabricmc.loom.task.RunGameTask;

import top.hendrixshen.magiclib.buildLogic.MagicLoomExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Set;

public final class MixinAuditRuns {
    private static final Set<String> EXCLUDED_MODS = Set.of("in-game-account-switcher", "imblocker-original");

    private MixinAuditRuns() {
    }

    public static void register(Project project) {
        LoomGradleExtensionAPI loom = project.getExtensions().getByType(LoomGradleExtensionAPI.class);
        boolean forgeLike = loom.getPlatform().get().isForgeLike();
        FileCollection excludedArtifacts = forgeLike ? project.getConfigurations()
                .getByName(JavaPlugin.RUNTIME_CLASSPATH_CONFIGURATION_NAME).getIncoming()
                .artifactView(view -> view.componentFilter(MixinAuditRuns::isExcludedMod)).getFiles() : null;
        MixinAuditRuns.register(project, loom, "mixinAuditClient", "client", excludedArtifacts);
        MixinAuditRuns.register(project, loom, "mixinAuditServer", "server", excludedArtifacts);
    }

    private static boolean isExcludedMod(ComponentIdentifier id) {
        if (!(id instanceof ModuleComponentIdentifier module)) {
            return false;
        }

        switch (module.getGroup()) {
            case "maven.modrinth":
                return EXCLUDED_MODS.contains(module.getModule());
            case "remapped.maven.modrinth":
                return EXCLUDED_MODS.stream().anyMatch(name -> module.getModule().startsWith(name + "-"));
            default:
                return false;
        }
    }

    private static void register(Project project, LoomGradleExtensionAPI loom, String name, String side,
                                 FileCollection excludedArtifacts) {
        RunConfigSettings config = loom.getRunConfigs().create(name, run -> {
            // The side presets install the deferred Forge/NeoForge launch templates.
            if ("client".equals(side)) {
                run.client();
                run.programArgs(loom.getRunConfigs().getByName(side).getProgramArgs());
            } else {
                run.server();
            }

            run.vmArg("-Dmagiclib.debug.mixinAuditor.enable=true");
            run.ideConfigGenerated(false);
            run.runDir("run/" + side);

            if (excludedArtifacts == null) {
                run.vmArg("-Dfabric.debug.disableModIds=ias,imblocker");
            }
        });
        File marker = project.getLayout().getBuildDirectory().file("mixinAudit/" + side + ".complete").get().getAsFile();
        String group = project.getRootProject().property("mod.id").toString();
        int minecraftVersion = MagicLoomExtension.get(project).getProjectDetail().get().getMinecraftVersionNumber();

        project.getTasks().named(LoomTasks.getRunConfigTaskName(config), RunGameTask.class, task -> {
            task.setGroup(group);
            task.systemProperty("magiclib.debug.mixinAuditor.completionMarker", marker.getAbsolutePath());

            if (excludedArtifacts != null) {
                // Snapshot the sources because setClasspath mutates Loom's live collection.
                ConfigurableFileCollection classpath = (ConfigurableFileCollection) task.getClasspath();
                FileCollection original = project.getObjects().fileCollection().from(new ArrayList<>(classpath.getFrom()));
                task.setClasspath(original.minus(excludedArtifacts));
            }

            task.doFirst(ignored -> MixinAuditRuns.prepareMarker(marker));

            if ("client".equals(side)) {
                File runDir = project.file(config.getRunDir());
                task.doFirst(ignored -> ClientOptionsPreset.write(runDir.toPath(), minecraftVersion));
            }

            task.doLast(ignored -> {
                if (!marker.isFile()) {
                    throw new GradleException("Minecraft exited before completing the " + side + " Mixin audit. Check the game log for the cause.");
                }
            });
        });
    }

    private static void prepareMarker(File marker) {
        try {
            Files.createDirectories(marker.toPath().getParent());
            Files.deleteIfExists(marker.toPath());
        } catch (IOException e) {
            throw new GradleException("Could not prepare Mixin audit marker: " + marker, e);
        }
    }
}
