package com.bytefacets.plugin.templating.task;


import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.TaskAction;

import java.io.File;

// https://docs.gradle.org/current/userguide/more_about_tasks.html#sec:task_input_output_annotations
public abstract class ProcessTemplates extends DefaultTask {
    @InputFiles
    public abstract ConfigurableFileCollection getTemplateFiles();

    public void templateFiles(FileCollection sourceFiles) {
        getTemplateFiles().from(sourceFiles);
    }

    @InputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    public void outputDirectory(File dir) {
        dir.mkdirs();
        getOutputDirectory().set(dir);
    }

    @TaskAction
    public void run() {
        final Configuration config = new Configuration(Configuration.VERSION_2_3_20);
        config.setDefaultEncoding("UTF-8");
        config.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        final KeyTemplateProcessor keyProcessor = new KeyTemplateProcessor(config);
        final KeyValueTemplateProcessor keyValueProcessor = new KeyValueTemplateProcessor(config);
        final AllTypesTemplateProcessor allTypesProcessor = new AllTypesTemplateProcessor(config);
        final File targetDir = getOutputDirectory().getAsFile().get();
        System.out.println("Running template processor with output dir: " + targetDir.getAbsolutePath());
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
