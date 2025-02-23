package com.bytefacets.plugin.templating;

import com.bytefacets.plugin.templating.task.ProcessTemplates;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.file.Directory;
import org.gradle.api.plugins.ExtensionAware;
import org.gradle.api.plugins.ExtensionContainer;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.SourceSetContainer;

import java.io.File;
import java.util.Map;

public class TypeTemplateProcessorPlugin implements Plugin<Project> {
    @Override
    public void apply(final Project project) {
        project.getPluginManager().apply(JavaPlugin.class);

        final TemplateProcessorSpec extension = registerExtension(project);
        registerProcessingTask(project, "main", extension.getMain());

        System.out.println("APPLYING!!");
//        SourceSetContainer sourceSets = target.getExtensions().getByType(SourceSetContainer.class);
//        SourceSet main = sourceSets.getByName(SourceSet.MAIN_SOURCE_SET_NAME);
//        main.getResources().etJava().setSrcDirs(Arrays.asList("src"));

        Map.of("main", extension.getMain(), "test", extension.getTest(),
                "testFixtures", extension.getTestFixtures())
                        .forEach((name, scope) -> {
                            System.out.println(name.toUpperCase() + " OUTPUT: " + scope.getOutputDirectory());
                        });
    }

    private void registerProcessingTask(final Project project, final String name, final TemplateScopeSpec spec) {
        final ProcessTemplates task = project.getTasks().create(String.format("generate-typed-%s-sources", name), ProcessTemplates.class);
        task.getTemplateFiles().setFrom(spec.getTemplateFiles());
        task.getOutputDirectory().set(spec.getOutputDirectory());
    }

    private TemplateProcessorSpec registerExtension(final Project project) {
        final TemplateProcessorSpec spec = project.getExtensions().create("byte-facets", TemplateProcessorSpec.class);
        spec.getGroup().convention("byte-facets");
        setConvention(project, "main", spec.getMain());
        setConvention(project, "test", spec.getTest());
        setConvention(project, "testFixtures", spec.getTestFixtures());
        return spec;
    }

    private void setConvention(final Project project, final String name, final TemplateScopeSpec spec) {
        spec.outputDirectory(new File(String.format("src/%s/generated", name)));
        spec.templateFiles(project.fileTree(String.format("src/%s/templates", name)));

    }

    private <T extends ExtensionAware> ExtensionAware ensureExtension(
            final ExtensionAware extensionAware, final String name, final Class<T> type) {
        final ExtensionContainer extensions = extensionAware.getExtensions();
        final Object maybeExt = extensions.findByName(name);
        if (maybeExt != null) {
            return (ExtensionAware) maybeExt;
        }

        return extensions.create(name, type);
    }
}
