package com.bytefacets.plugin.templating.task;

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.concurrent.atomic.AtomicBoolean;
import org.gradle.api.logging.Logger;

final class FileHelper {
    private FileHelper() {}

    static File targetParentDir(
            final Logger logger, final File templateFile, final File outputDir) {
        final LinkedList<String> subDir = new LinkedList<>();
        final AtomicBoolean collect = new AtomicBoolean(false);
        templateFile
                .getParentFile()
                .toPath()
                .iterator()
                .forEachRemaining(
                        path -> {
                            if (collect.get()) {
                                subDir.add(path.toString());
                            } else if (path.toString().equals("templates")) {
                                collect.set(true);
                            }
                        });
        logger.debug("SubDir path collected from {}: {}", templateFile.getParentFile(), subDir);
        if (subDir.isEmpty()) {
            return outputDir;
        }
        final File result =
                new File(
                        outputDir,
                        Path.of(subDir.removeFirst(), subDir.toArray(new String[0]))
                                .toFile()
                                .getPath());
        logger.debug("Writing files generated from {} into {}", templateFile, result);
        return result;
    }

    static String targetFileName(final File templateFile, final PhiloType type) {
        return templateFile
                .getName()
                .replaceFirst("Key", type.getTypeName())
                .replace(".ftl", ".java");
    }

    static String targetFileName(
            final File templateFile, final PhiloType keyType, final PhiloType valueType) {
        return templateFile
                .getName()
                .replaceFirst("Key", keyType.getTypeName())
                .replaceFirst("Value", valueType.getTypeName())
                .replace(".ftl", ".java");
    }
}
