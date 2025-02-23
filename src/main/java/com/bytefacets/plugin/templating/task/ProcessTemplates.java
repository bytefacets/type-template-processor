package com.bytefacets.plugin.templating.task;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import java.io.File;
import java.util.List;
import java.util.Set;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.TaskAction;

// https://docs.gradle.org/current/userguide/more_about_tasks.html#sec:task_input_output_annotations
public abstract class ProcessTemplates extends DefaultTask {
    @InputFiles
    public abstract ConfigurableFileCollection getTemplateFiles();

    public void templateFiles(final FileCollection sourceFiles) {
        getTemplateFiles().from(sourceFiles);
    }

    @InputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    @SuppressFBWarnings("RV_RETURN_VALUE_IGNORED_BAD_PRACTICE")
    public void outputDirectory(final File dir) {
        dir.mkdirs();
        getOutputDirectory().set(dir);
    }

    @Input
    public abstract ListProperty<String> getExcludedFiles();

    public void excludedFiles(final List<String> excludedFiles) {
        getExcludedFiles().set(excludedFiles);
    }

    @TaskAction
    public void run() {
        final Configuration config = new Configuration(Configuration.VERSION_2_3_20);
        config.setDefaultEncoding("UTF-8");
        config.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        final Set<String> excluded = Set.copyOf(getExcludedFiles().get());
        final KeyTemplateProcessor keyProcessor = new KeyTemplateProcessor(config, excluded);
        final KeyValueTemplateProcessor keyValueProcessor =
                new KeyValueTemplateProcessor(config, excluded);
        final AllTypesTemplateProcessor allTypesProcessor = new AllTypesTemplateProcessor(config);
        final File targetDir = getOutputDirectory().getAsFile().get();
        getTemplateFiles()
                .forEach(
                        file -> {
                            if (file.getName().contains("KeyValue")) {
                                System.out.println(file.getAbsolutePath());
                                keyValueProcessor.processTemplateFile(file, targetDir);
                            } else if (file.getName().contains("Key")) {
                                System.out.println(file.getAbsolutePath());
                                keyProcessor.processTemplateFile(file, targetDir);
                            } else if (file.getName().contains("AllTypes_")) {
                                System.out.println(file.getAbsolutePath());
                                allTypesProcessor.processTemplateFile(file, targetDir);
                            }
                        });
    }
}
