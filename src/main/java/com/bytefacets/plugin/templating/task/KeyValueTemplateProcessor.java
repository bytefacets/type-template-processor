package com.bytefacets.plugin.templating.task;

import static com.bytefacets.plugin.templating.task.FileHelper.targetFileName;
import static com.bytefacets.plugin.templating.task.FileHelper.targetParentDir;
import static com.bytefacets.plugin.templating.task.PhiloType.createKeyValueTemplateData;
import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import freemarker.template.Configuration;
import freemarker.template.Template;
import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;

final class KeyValueTemplateProcessor {
    private final Configuration config;
    private final Set<String> excludedFileNames;

    KeyValueTemplateProcessor(final Configuration config, final Set<String> excluded) {
        this.config = requireNonNull(config, "config");
        this.excludedFileNames = requireNonNullElse(excluded, Set.of());
    }

    @SuppressFBWarnings("RV_RETURN_VALUE_IGNORED_BAD_PRACTICE")
    void processTemplateFile(final File templateFile, final File targetDir) {
        try {
            config.setDirectoryForTemplateLoading(templateFile.getParentFile());
            final Template template = config.getTemplate(templateFile.getName());
            final File resultParent = targetParentDir(templateFile, targetDir);
            resultParent.mkdirs();

            Arrays.stream(PhiloType.values())
                    .filter(type -> !type.equals(PhiloType.Bool))
                    .forEach(
                            keyType -> {
                                processTemplateKeys(keyType, template, resultParent, templateFile);
                            });
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private void processTemplateKeys(
            final PhiloType keyType,
            final Template template,
            final File resultParent,
            final File templateFile) {
        Arrays.stream(PhiloType.values())
                .forEach(
                        valueType -> {
                            final File resultFile =
                                    new File(
                                            resultParent,
                                            targetFileName(templateFile, keyType, valueType));
                            processType(keyType, valueType, template, resultFile);
                        });
    }

    private void processType(
            final PhiloType keyType,
            final PhiloType valueType,
            final Template template,
            final File resultFile) {
        if (excludedFileNames.contains(resultFile.getName())) {
            return;
        }
        try (Writer out = new FileWriter(resultFile, StandardCharsets.UTF_8)) {
            template.process(createKeyValueTemplateData(keyType, valueType), out);
            out.write(System.lineSeparator());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
