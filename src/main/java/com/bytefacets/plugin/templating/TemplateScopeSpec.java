package com.bytefacets.plugin.templating;

import java.io.File;
import java.util.List;
import javax.inject.Inject;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.InputFiles;

@SuppressFBWarnings({"EI_EXPOSE_REP", "RV_RETURN_VALUE_IGNORED_BAD_PRACTICE"})
public class TemplateScopeSpec {
    private final DirectoryProperty outputDirectory;
    private final ListProperty<String> excludedFiles;
    private final ConfigurableFileCollection templateFiles;

    @Inject
    public TemplateScopeSpec(final ObjectFactory objectFactory) {
        this.outputDirectory = objectFactory.directoryProperty();
        this.excludedFiles = objectFactory.listProperty(String.class);
        this.templateFiles = objectFactory.fileCollection();
    }

    @InputDirectory
    public DirectoryProperty getOutputDirectory() {
        return outputDirectory;
    }

    @Input
    public ListProperty<String> getExcludedFiles() {
        return excludedFiles;
    }

    public void excludedFiles(final List<String> excludedFiles) {
        getExcludedFiles().set(excludedFiles);
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    public void outputDirectory(final File dir) {
        dir.mkdirs();
        getOutputDirectory().set(dir);
    }

    @InputFiles
    public ConfigurableFileCollection getTemplateFiles() {
        return templateFiles;
    }

    public void templateFiles(final FileCollection sourceFiles) {
        getTemplateFiles().from(sourceFiles);
    }
}
