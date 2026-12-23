package top.hendrixshen.magiclib.buildLogic.config;

import net.fabricmc.loom.LoomGradlePlugin;

import org.gradle.api.Project;
import org.gradle.language.jvm.tasks.ProcessResources;
import org.jetbrains.annotations.NotNull;

import net.fabricmc.loom.api.LoomGradleExtensionAPI;
import net.fabricmc.loom.util.ModPlatform;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProcessResourcesMCConfig extends ProcessResourcesConfig {
    private ModPlatform modPlatform;

    @Override
    public void apply(@NotNull Project project) {
        // We need to wait for the configuration to evaluate before we can release magic
        // in order to inject subproject's own input configuration.
        project.afterEvaluate(super::apply);
        project.getPlugins().withType(LoomGradlePlugin.class).configureEach(plugin -> {
            this.modPlatform = project.getExtensions().getByType(LoomGradleExtensionAPI.class).getPlatform().get();
        });
    }

    @Override
    public void addInputProperty(Project project, ProcessResources task) {
        super.addInputProperty(project, task);
        Map<String, Object> map = new HashMap<>();
        map.put("minecraft_dependency", project.property("dependencies.minecraft_dependency"));
        task.getInputs().properties(map);
    }

    @Override
    public void filesMatching(Project project, ProcessResources task) {
        List<String> templates = ProcessResourcesConfig.modMetadataTemplates(this.modPlatform.id());
        this.expandModMetadata(project, task, templates);

        if (!this.modPlatform.isForgeLike()) {
            task.exclude("META-INF");
        }

        // NeoForge's list is a superset of the Forge templates.
        for (String template : Arrays.asList("fabric", "neoforge")) {
            for (String pattern : ProcessResourcesConfig.modMetadataTemplates(template)) {
                if (!templates.contains(pattern)) {
                    task.exclude(pattern);
                }
            }
        }
    }

    @Override
    public void addExtraFile(Project project, ProcessResources task) {
        Path rootDir = project.getRootDir().toPath();
        Project parent = project.getParent();
        assert parent != null;
        task.from(rootDir.resolve("LICENSE"));
        task.from(rootDir.resolve("icon.png"), spec -> {
            if (this.modPlatform == ModPlatform.FABRIC) {
                spec.into("assets/" + parent.property("mod.id"));
            }
        });
    }
}
