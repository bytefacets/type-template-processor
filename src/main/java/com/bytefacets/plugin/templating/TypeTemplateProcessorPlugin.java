package com.bytefacets.plugin.templating;

import com.bytefacets.plugin.templating.task.ProcessTemplates;
import java.io.File;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPlugin;

public class TypeTemplateProcessorPlugin implements Plugin<Project> {
    @Override
    public void apply(final Project project) {
        project.getPluginManager().apply(JavaPlugin.class);

        final TemplateProcessorSpec extension = registerExtension(project);
        registerProcessingTask(project, "main", extension.getMain());
        registerProcessingTask(project, "test", extension.getTest());
        registerProcessingTask(project, "testFixtures", extension.getTestFixtures());
    }

    private void registerProcessingTask(
            final Project project, final String name, final TemplateScopeSpec spec) {
        final ProcessTemplates task =
                project.getTasks()
                        .create(
                                String.format("generate-typed-%s-sources", name),
                                ProcessTemplates.class);
        task.getTemplateFiles().setFrom(spec.getTemplateFiles());
        task.getOutputDirectory().set(spec.getOutputDirectory());
        task.getExcludedFiles().set(spec.getExcludedFiles());
    }

    private TemplateProcessorSpec registerExtension(final Project project) {
        final TemplateProcessorSpec spec =
                project.getExtensions()
                        .create("template_processor", TemplateProcessorSpec.class, project);
        spec.getGroup().convention("byte-facets");
        setConvention(project, "main", spec.getMain());
        setConvention(project, "test", spec.getTest());
        setConvention(project, "testFixtures", spec.getTestFixtures());
        return spec;
    }

    private void setConvention(
            final Project project, final String name, final TemplateScopeSpec spec) {
        spec.outputDirectory(new File(String.format("src/%s/generated", name)));
        spec.templateFiles(project.fileTree(String.format("src/%s/templates", name)));
    }
}
