package com.bytefacets.plugin.templating;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class TypeTemplateProcessorPluginTest {
    //@TempDir
    File testProjectDir = new File("build/test_project");
    private File settingsFile;
    private File buildFile;

    @BeforeEach
    void setUp() {
        testProjectDir.mkdirs();
        settingsFile = new File(testProjectDir, "settings.gradle.kts");
        buildFile = new File(testProjectDir, "build.gradle.kts");
        write("", settingsFile);
    }

    private Env createTemplates(final String name) {
        final File generatedDir = new File(testProjectDir, "src/" + name + "/generated");
        final File templateDir = new File(testProjectDir, "src/" + name + "/templates/com/bytefacets/test");
        System.out.println("Created " + templateDir.getAbsolutePath());
        System.out.println("Created " + generatedDir.getAbsolutePath());
        generatedDir.mkdirs();
        templateDir.mkdirs();
        final String content = """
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
        final String content = """
                 plugins {
                    id("com.bytefacets.template-processor")
                 }
                 apply(plugin = "com.bytefacets.template-processor")
                 //apply<TypeTemplateProcessorPlugin>()
                 //configure<org.example.HelloWorldExtension>{
                 //   message = "Hello World!"
                 //}
         """;
        write(content,buildFile);
        final var env = createTemplates("main");

        final BuildResult result = GradleRunner.create().withProjectDir(testProjectDir)
                .withArguments("generate-typed-main-sources", "--stacktrace")
                .withPluginClasspath().forwardOutput().build();
        System.out.println(result.getOutput());
        assertThat(result.getOutput(), containsString(" "));
        env.iterateGenerated(file -> System.out.println("FOUND GENERATED FILE: " + file));
        //assertThat(result.task("").getOutcome(), equalTo(TaskOutcome.SUCCESS));
    }

    private void write(final String content, final File file) {
        try(FileOutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
    }

    private record Env(File templateDir, File generatedDir) {

        void iterateGenerated(final Consumer<File> visitor) {
            System.out.println("Iterating generated dir " + generatedDir.getAbsolutePath());
            iterateGenerated(generatedDir, visitor);
        }

        private void iterateGenerated(final File parent, final Consumer<File> visitor) {
            final File[] array = parent.listFiles();
            if(array == null) {
                return;
            }
            for(File  file : array) {
                if(file.isDirectory()) {
                    iterateGenerated(file, visitor);
                } else {
                    visitor.accept(file);
                }
            }
        }
    }
}
