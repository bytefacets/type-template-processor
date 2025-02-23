package com.bytefacets.plugin.templating;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;

import com.bytefacets.plugin.templating.task.PhiloType;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@SuppressFBWarnings("RV_RETURN_VALUE_IGNORED_BAD_PRACTICE")
public class TypeTemplateProcessorPluginTest {
    @TempDir File testProjectDir; // = new File("build/test_project");
    private File settingsFile;
    private File buildFile;

    @BeforeEach
    void setUp() {
        testProjectDir.mkdirs();
        settingsFile = new File(testProjectDir, "settings.gradle.kts");
        buildFile = new File(testProjectDir, "build.gradle.kts");
        write("", settingsFile);
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    private Env createTemplates(final String name) {
        final File generatedDir = new File(testProjectDir, "src/" + name + "/generated");
        final File templateDir =
                new File(testProjectDir, "src/" + name + "/templates/com/bytefacets/test");
        generatedDir.mkdirs();
        templateDir.mkdirs();
        final String content =
                """
                public ${type.typeName}Example {
                    ${type.arrayType} internal;
                }
                """;
        final File templateFile = new File(templateDir, "KeyExample.ftl");
        write(content, templateFile);
        return new Env(templateDir, generatedDir);
    }

    @Test
    void shouldRegister() {
        final String content =
                """
                 plugins {
                    id("com.bytefacets.template_processor")
                 }
                 apply(plugin = "com.bytefacets.template_processor")
         """;
        write(content, buildFile);
        final var env = createTemplates("main");

        final BuildResult result =
                GradleRunner.create()
                        .withProjectDir(testProjectDir)
                        .withArguments("generate-typed-main-sources", "--stacktrace")
                        .withPluginClasspath()
                        .forwardOutput()
                        .build();
        System.out.println(result.getOutput());
        assertThat(result.getOutput(), containsString(" "));
        final List<File> files = new ArrayList<>();
        env.iterateGenerated(files::add);
        assertThat(files, hasSize(PhiloType.values().length));
        assertThat(files, containsInAnyOrder(env.expectedExcept()));
    }

    // groovy
    // myPlugin {
    //    messages = ["Hello", "Gradle", "Custom DSL"]
    // }

    @ParameterizedTest
    @ValueSource(strings = {"main", "test", "testFixtures"})
    void shouldExcludeFiles(final String scope) {
        final String content =
                """
                 plugins {
                    id("com.bytefacets.template_processor")
                 }
                 apply(plugin = "com.bytefacets.template_processor")
                 template_processor {
                    __TEST__ {
                        excludedFiles.set(listOf("BoolExample.java"))
                    }
                 }
         """;
        write(content.replace("__TEST__", scope), buildFile);
        final var env = createTemplates(scope);

        final BuildResult result =
                GradleRunner.create()
                        .withProjectDir(testProjectDir)
                        .withArguments(
                                String.format("generate-typed-%s-sources", scope), "--stacktrace")
                        .withPluginClasspath()
                        .forwardOutput()
                        .build();
        System.out.println(result.getOutput());
        assertThat(result.getOutput(), containsString(" "));
        final List<File> files = new ArrayList<>();
        env.iterateGenerated(files::add);
        assertThat(files, hasSize(PhiloType.values().length - 1));
        assertThat(files, containsInAnyOrder(env.expectedExcept(PhiloType.Bool)));
    }

    private void write(final String content, final File file) {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private record Env(File templateDir, File generatedDir) {

        File expected(final PhiloType type) {
            return new File(
                    generatedDir, "com/bytefacets/test/" + type.getTypeName() + "Example.java");
        }

        Object[] expectedExcept(final PhiloType... excluded) {
            return Stream.of(PhiloType.values())
                    .filter(type -> !Set.of(excluded).contains(type))
                    .map(this::expected)
                    .toArray();
        }

        void iterateGenerated(final Consumer<File> visitor) {
            iterateGenerated(generatedDir, visitor);
        }

        private void iterateGenerated(final File parent, final Consumer<File> visitor) {
            final File[] array = parent.listFiles();
            if (array == null) {
                return;
            }
            for (File file : array) {
                if (file.isDirectory()) {
                    iterateGenerated(file, visitor);
                } else {
                    visitor.accept(file);
                }
            }
        }
    }
}
