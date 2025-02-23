package com.bytefacets.plugin.templating.task;

import freemarker.template.Configuration;
import freemarker.template.Template;

import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.util.Arrays;
import java.util.Set;

import static java.util.Objects.requireNonNull;

final class KeyTemplateProcessor {
    private final Configuration config;
    private final Set<String> excludedFileNames =
            Set.of(
                    "BoolKeyedCollection.java",
                    "BaseBoolHeap.java",
                    "BaseBoolIndex.java",
                    "BoolIndexedSet.java",
                    "BoolIndexedTable.java",
                    "BoolIndexedTableTest.java",
                    "BoolIndexedSetTest.java",
                    "BoolTableHandle.java", "BoolIndexedTableBuilder.java", "BoolRowInterner.java");

    KeyTemplateProcessor(final Configuration config) {
        this.config = requireNonNull(config, "config");
    }

    void processTemplateFile(final File templateFile, final File targetDir) {
        try {
            config.setDirectoryForTemplateLoading(templateFile.getParentFile());
            Template template = config.getTemplate(templateFile.getName());
            File resultParent = computeTargetSubDir(templateFile, targetDir);
            resultParent.mkdirs();

            Arrays.stream(PhiloType.values())
                    .forEach(
                            type -> {
                                File resultFile =
                                        new File(resultParent, targetFileName(templateFile, type));
                                processType(type, template, resultFile);
                            });
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private String targetFileName(final File templateFile, final PhiloType keyType) {
        return templateFile
                .getName()
                .replaceFirst("Key", keyType.getTypeName())
                .replace(".ftl", ".java");
    }

    private void processType(PhiloType type, Template template, File resultFile) {
        if (excludedFileNames.contains(resultFile.getName())) {
            return;
        }
        try (Writer out = new FileWriter(resultFile)) {
            template.process(type.createTemplateData(), out);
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
