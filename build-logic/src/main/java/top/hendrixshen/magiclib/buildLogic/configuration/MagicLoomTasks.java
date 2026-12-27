package top.hendrixshen.magiclib.buildLogic.configuration;

import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.internal.provider.PropertyFactory;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.internal.jvm.inspection.JavaInstallationCapability;
import org.gradle.jvm.toolchain.JavaLauncher;
import org.gradle.jvm.toolchain.internal.DefaultToolchainJavaCompiler;
import org.gradle.jvm.toolchain.internal.DefaultToolchainJavaLauncher;
import org.gradle.jvm.toolchain.internal.JavaCompilerFactory;
import org.gradle.jvm.toolchain.internal.JavaToolchain;
import org.gradle.jvm.toolchain.internal.JavaToolchainQueryService;
import org.gradle.jvm.toolchain.internal.SpecificInstallationToolchainSpec;

import net.fabricmc.loom.api.LoomGradleExtensionAPI;
import net.fabricmc.loom.task.LoomTasks;
import net.fabricmc.loom.task.RunGameTask;
import net.fabricmc.loom.task.prod.AbstractProductionRunTask;

import top.hendrixshen.magiclib.buildLogic.MagicLoomExtension;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import javax.inject.Inject;

public abstract class MagicLoomTasks implements Runnable {
    @Inject
    protected abstract Project getProject();

    @Inject
    protected abstract PropertyFactory getPropertyFactory();

    @Inject
    protected abstract JavaToolchainQueryService getToolchainQueryService();

    @Inject
    protected abstract JavaCompilerFactory getJavaCompilerFactory();

    @Override
    public void run() {
        Project project = this.getProject();
        boolean build = this.enabled("magiclib.experimental.targetJdk.build");
        boolean run = this.enabled("magiclib.experimental.targetJdk.run");
        boolean audit = this.enabled("magiclib.experimental.targetJdk.audit");
        boolean acceptEula = this.enabled("magiclib.acceptMinecraftEula");

        if (!(build || run || audit || acceptEula)) {
            return;
        }

        int version = JavaPluginConfiguration.getTargetJava(MagicLoomExtension.get(project).getProjectDetail().get());
        JavaToolchain toolchain = build || run || audit ? this.findToolchain(version) : null;

        if (build && toolchain != null) {
            project.getTasks().withType(JavaCompile.class).configureEach(task -> {
                task.getJavaCompiler().set(new DefaultToolchainJavaCompiler(toolchain, this.getJavaCompilerFactory()));

                if (version == 8) {
                    task.getOptions().getRelease().unsetConvention();
                }
            });
        }

        JavaLauncher targetLauncher = toolchain != null && (run || audit) ? new DefaultToolchainJavaLauncher(toolchain) : null;

        if (run && targetLauncher != null) {
            project.getTasks().withType(AbstractProductionRunTask.class).configureEach(task -> task.getJavaLauncher().set(targetLauncher));
        }

        LoomGradleExtensionAPI loom = project.getExtensions().getByType(LoomGradleExtensionAPI.class);
        project.getTasks().withType(RunGameTask.class).configureEach(task -> {
            boolean auditTask = task.getName().startsWith("runMixinAudit");

            if (targetLauncher != null && (auditTask ? audit : run)) {
                task.getJavaLauncher().set(targetLauncher);
            }

            if (acceptEula) {
                loom.getRunConfigs().stream()
                        .filter(config -> "server".equals(config.getEnvironment()) && LoomTasks.getRunConfigTaskName(config).equals(task.getName()))
                        .findFirst()
                        .ifPresent(config -> {
                            File eula = project.file(config.getRunDir() + "/eula.txt");
                            task.doFirst(ignored -> MagicLoomTasks.acceptEula(eula.toPath()));
                        });
            }
        });
    }

    private boolean enabled(String name) {
        return this.getProject().getProviders().gradleProperty(name).map(Boolean::parseBoolean).getOrElse(false);
    }

    private JavaToolchain findToolchain(int version) {
        Project project = this.getProject();
        String variable = "JAVA" + version + "_HOME";
        String home = project.getProviders().environmentVariable(variable).getOrElse("");

        if (!home.isBlank()) {
            try {
                SpecificInstallationToolchainSpec spec = SpecificInstallationToolchainSpec.fromJavaHome(this.getPropertyFactory(), project.file(home));
                JavaToolchain toolchain = this.getToolchainQueryService().findMatchingToolchain(spec, JavaInstallationCapability.JDK_CAPABILITIES).get();

                if (toolchain.getLanguageVersion().asInt() == version) {
                    return toolchain;
                }
            } catch (GradleException e) {
                project.getLogger().info("Could not use {} for {}.", variable, project.getPath(), e);
            }
        }

        project.getLogger().warn("{}: {} is missing or is not a usable JDK {}; tasks configured to prefer the target JDK will use Gradle's JDK {}.",
                project.getPath(), variable, version, System.getProperty("java.version"));
        return null;
    }

    private static void acceptEula(Path path) {
        Properties properties = new Properties();

        try {
            if (Files.exists(path)) {
                try (InputStream input = Files.newInputStream(path)) {
                    properties.load(input);
                }

                if (Boolean.parseBoolean(properties.getProperty("eula"))) {
                    return;
                }
            }

            Files.createDirectories(path.getParent());
            properties.setProperty("eula", "true");

            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "Agreed via -Pmagiclib.acceptMinecraftEula=true (https://aka.ms/MinecraftEULA)");
            }
        } catch (IOException e) {
            throw new GradleException("Could not update Minecraft EULA file: " + path, e);
        }
    }
}
