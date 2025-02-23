package com.bytefacets.plugin.templating.task;

import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.DefaultObjectWrapperBuilder;
import freemarker.template.SimpleHash;
import freemarker.template.Template;
import freemarker.template.TemplateHashModel;
import freemarker.template.TemplateModelException;

import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.util.List;

import static java.util.Objects.requireNonNull;

final class AllTypesTemplateProcessor {
    private final Configuration config;
    private static final DefaultObjectWrapper wrapper;

    static {
        DefaultObjectWrapperBuilder builder =
                new DefaultObjectWrapperBuilder(Configuration.VERSION_2_3_21);
        // Set desired BeansWrapper configuration properties:
        builder.setUseModelCache(true);
        builder.setExposeFields(true);
        wrapper = builder.build();
    }

    AllTypesTemplateProcessor(final Configuration config) {
        this.config = requireNonNull(config, "config");
    }

    void processTemplateFile(final File templateFile, final File targetDir) {
        try {
            config.setDirectoryForTemplateLoading(templateFile.getParentFile());
            final Template template = config.getTemplate(templateFile.getName());
            final File resultParent = computeTargetSubDir(templateFile, targetDir);
            resultParent.mkdirs();
            final File resultFile = new File(resultParent, targetFileName(templateFile));
            process(template, resultFile);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private String targetFileName(final File templateFile) {
        return templateFile
                .getName()
                .replaceFirst("AllTypes_", "")
                .replace(".ftl", ".java");
    }

    private void process(final Template template, File resultFile) {
        try (Writer out = new FileWriter(resultFile)) {
            template.process(createTemplateData(), out);
            out.write(System.lineSeparator());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    TemplateHashModel createTemplateData() {
        final SimpleHash hash = new SimpleHash(wrapper);
        try {
            hash.put("types", wrapper.wrap(List.of(PhiloType.values())));
        } catch (TemplateModelException e) {
            throw new RuntimeException(e);
        }
        return hash;
    }

    private File computeTargetSubDir(File templateFile, File targetDir) {
        String parentPath = templateFile.getParent();
        String subDir = parentPath.substring(parentPath.lastIndexOf("com/bytefacets"));
        return new File(targetDir, subDir);
    }

}
