package com.bytefacets.plugin.templating;

import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.InputFiles;

import java.io.File;

public abstract class TemplateScopeSpec {

    @InputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    public void outputDirectory(File dir) {
        dir.mkdirs();
        getOutputDirectory().set(dir);
    }

    @InputFiles
    public abstract ConfigurableFileCollection getTemplateFiles();

    public void templateFiles(final FileCollection sourceFiles) {
        getTemplateFiles().from(sourceFiles);
    }
}
