package com.bytefacets.plugin.templating.task;

import static java.util.Objects.requireNonNull;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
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
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.gradle.api.logging.Logger;

final class AllTypesTemplateProcessor {
    private final Logger logger;
    private final Configuration config;
    private static final DefaultObjectWrapper wrapper;

    static {
        final DefaultObjectWrapperBuilder builder =
                new DefaultObjectWrapperBuilder(Configuration.VERSION_2_3_21);
        // Set desired BeansWrapper configuration properties:
        builder.setUseModelCache(true);
        builder.setExposeFields(true);
        wrapper = builder.build();
    }

    AllTypesTemplateProcessor(final Logger logger, final Configuration config) {
        this.logger = requireNonNull(logger, "logger");
        this.config = requireNonNull(config, "config");
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    @SuppressFBWarnings("RV_RETURN_VALUE_IGNORED_BAD_PRACTICE")
    void processTemplateFile(final File templateFile, final File targetDir) {
        try {
            config.setDirectoryForTemplateLoading(templateFile.getParentFile());
            final Template template = config.getTemplate(templateFile.getName());
            final File resultParent = FileHelper.targetParentDir(logger, templateFile, targetDir);
            resultParent.mkdirs();
            final File resultFile = new File(resultParent, targetFileName(templateFile));
            process(template, resultFile);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private String targetFileName(final File templateFile) {
        return templateFile.getName().replaceFirst("AllTypes_", "").replace(".ftl", ".java");
    }

    private void process(final Template template, final File resultFile) {
        try (Writer out = new FileWriter(resultFile, StandardCharsets.UTF_8)) {
            template.process(createTemplateData(), out);
            out.write(System.lineSeparator());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    TemplateHashModel createTemplateData() {
        final SimpleHash hash = new SimpleHash(wrapper);
        try {
            final var types = Stream.of(PhiloType.values()).map(TypeWrapper::singleType).toList();
            hash.put("types", wrapper.wrap(types));
        } catch (TemplateModelException e) {
            throw new RuntimeException(e);
        }
        return hash;
    }
}
