package top.hendrixshen.magiclib.buildLogic.configuration;

import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.Dependency;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.Directory;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.tasks.Delete;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.UntrackedTask;
import org.gradle.jvm.tasks.Jar;

import net.fabricmc.loom.api.LoomGradleExtensionAPI;
import net.fabricmc.loom.task.prod.ClientProductionRunTask;
import net.fabricmc.loom.task.prod.ServerProductionRunTask;
import net.fabricmc.loom.util.Constants;
import net.fabricmc.loom.util.ModPlatform;

import top.hendrixshen.magiclib.buildLogic.MagicLoomExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ProductionRuns {
    private ProductionRuns() {
    }

    public static void register(Project project, List<Project> requiredProjects, Dependency... externalMods) {
        LoomGradleExtensionAPI loom = project.getExtensions().getByType(LoomGradleExtensionAPI.class);

        if (loom.getPlatform().get() != ModPlatform.FABRIC) {
            return;
        }

        List<Dependency> dependencies = new ArrayList<>(List.of(externalMods));
        dependencies.add(project.getDependencies().project(Map.of("path", ":magiclib-core:fabric", "configuration", "shadow")));
        Configuration requiredMods = project.getConfigurations().detachedConfiguration(dependencies.toArray(Dependency[]::new));
        requiredMods.setTransitive(false);

        // Reuse each sibling's production dependencies, never its development classpath.
        ConfigurableFileCollection mods = project.getObjects().fileCollection().from(requiredMods);

        for (Project requiredProject : requiredProjects) {
            boolean unobfuscated = MagicLoomExtension.get(requiredProject).getProjectDetail().get().isUnobfuscatedVersion();
            mods.from(requiredProject.getTasks().named(unobfuscated ? "jar" : "remapJar", Jar.class).flatMap(Jar::getArchiveFile));
            mods.from(requiredProject.getConfigurations().named(Constants.Configurations.PRODUCTION_RUNTIME_MODS));
        }

        // Loom adds both the current project's release JAR and this configuration to each launch.
        project.getDependencies().add(Constants.Configurations.PRODUCTION_RUNTIME_MODS, mods);

        List<String> clientArgs = List.copyOf(loom.getRunConfigs().getByName("client").getProgramArgs());
        String group = project.getRootProject().property("mod.id").toString();
        Directory clientDir = project.getLayout().getProjectDirectory().dir("run/productionClient");
        Directory serverDir = project.getLayout().getProjectDirectory().dir("run/productionServer");
        int minecraftVersion = MagicLoomExtension.get(project).getProjectDetail().get().getMinecraftVersionNumber();

        project.getTasks().register("runProductionClient", SharedAssetsClientRunTask.class, task -> {
            task.setGroup(group);
            task.setDescription("Runs the Fabric client with the packaged mod.");
            task.getRunDir().set(clientDir);
            task.getProgramArgs().addAll(clientArgs);
            task.doFirst(run -> ClientOptionsPreset.write(((SharedAssetsClientRunTask) run).getRunDir().get().getAsFile().toPath(), minecraftVersion));
        });
        project.getTasks().register("runProductionServer", ServerProductionRunTask.class, task -> {
            task.setGroup(group);
            task.setDescription("Runs the Fabric dedicated server with the packaged mod.");
            task.getRunDir().set(serverDir);
        });

        TaskProvider<Delete> cleanClient = project.getTasks().register("cleanRunProductionClient", Delete.class, task -> {
            task.setGroup(group);
            task.setDescription("Deletes the Fabric production client run directory.");
            task.delete(clientDir);
        });
        TaskProvider<Delete> cleanServer = project.getTasks().register("cleanRunProductionServer", Delete.class, task -> {
            task.setGroup(group);
            task.setDescription("Deletes the Fabric production server run directory.");
            task.delete(serverDir);
        });
        project.getTasks().named("cleanRuns", Delete.class).configure(task -> task.dependsOn(cleanClient, cleanServer));
    }

    @UntrackedTask(because = "Always run the game against the current production instance.")
    public abstract static class SharedAssetsClientRunTask extends ClientProductionRunTask {
        // Loom already depends on this project's downloadAssets. The shared cache is also an output
        // of other projects' downloadAssets tasks, which are not inputs to this particular launch.
        @Override
        @Internal
        protected abstract DirectoryProperty getAssetsDir();
    }
}
