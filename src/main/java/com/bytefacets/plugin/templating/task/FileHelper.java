package com.bytefacets.plugin.templating.task;

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

final class FileHelper {
    private FileHelper() {}

    static File targetParentDir(final File templateFile, final File outputDir) {
        final List<String> subDir = new LinkedList<>();
        final AtomicBoolean collect = new AtomicBoolean(false);
        templateFile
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
        subDir.removeLast(); // the file part
        return new File(
                outputDir,
                Path.of(subDir.removeFirst(), subDir.toArray(new String[0])).toFile().getPath());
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
