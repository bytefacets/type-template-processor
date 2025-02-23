package com.bytefacets.plugin.templating.task;

import static com.bytefacets.plugin.templating.task.PhiloType.createKeyValueTemplateData;
import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import freemarker.template.Configuration;
import freemarker.template.Template;
import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.util.Arrays;
import java.util.Set;

final class KeyValueTemplateProcessor {
    private final Configuration config;
    private final Set<String> excludedFileNames;

    KeyValueTemplateProcessor(final Configuration config, final Set<String> excluded) {
        this.config = requireNonNull(config, "config");
        this.excludedFileNames = requireNonNullElse(excluded, Set.of());
    }

    void processTemplateFile(final File templateFile, final File targetDir) {
        try {
            config.setDirectoryForTemplateLoading(templateFile.getParentFile());
            final Template template = config.getTemplate(templateFile.getName());
            final File resultParent = computeTargetSubDir(templateFile, targetDir);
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
                            File resultFile =
                                    new File(
                                            resultParent,
                                            targetFileName(templateFile, keyType, valueType));
                            processType(keyType, valueType, template, resultFile);
                        });
    }

    private String targetFileName(
            final File templateFile, final PhiloType keyType, final PhiloType valueType) {
        return templateFile
                .getName()
                .replaceFirst("Key", keyType.getTypeName())
                .replaceFirst("Value", valueType.getTypeName())
                .replace(".ftl", ".java");
    }

    private void processType(
            PhiloType keyType, final PhiloType valueType, Template template, File resultFile) {
        if (excludedFileNames.contains(resultFile.getName())) {
            return;
        }
        try (Writer out = new FileWriter(resultFile)) {
            template.process(createKeyValueTemplateData(keyType, valueType), out);
            out.write(System.lineSeparator());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private File computeTargetSubDir(File templateFile, File targetDir) {
        String parentPath = templateFile.getParent();
        String subDir = parentPath.substring(parentPath.lastIndexOf("com/bytefacets"));
        return new File(targetDir, subDir);
    }
}
