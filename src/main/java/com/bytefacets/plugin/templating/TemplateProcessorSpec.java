package com.bytefacets.plugin.templating;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.gradle.api.Project;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;

@SuppressFBWarnings("EI_EXPOSE_REP")
public class TemplateProcessorSpec {
    private final Property<String> group;
    private final TemplateScopeSpec main;
    private final TemplateScopeSpec test;
    private final TemplateScopeSpec testFixtures;

    @SuppressFBWarnings("CT_CONSTRUCTOR_THROW")
    public TemplateProcessorSpec(final Project project) {
        this.group = project.getObjects().property(String.class);
        this.main = project.getObjects().newInstance(TemplateScopeSpec.class);
        this.test = project.getObjects().newInstance(TemplateScopeSpec.class);
        this.testFixtures = project.getObjects().newInstance(TemplateScopeSpec.class);
        project.getExtensions().add("main", main);
        project.getExtensions().add("test", test);
        project.getExtensions().add("testFixtures", testFixtures);
    }

    @Input
    public Property<String> getGroup() {
        return group;
    }

    public void group(final String group) {
        getGroup().set(group);
    }

    public TemplateScopeSpec getMain() {
        return main;
    }

    public TemplateScopeSpec getTest() {
        return test;
    }

    public TemplateScopeSpec getTestFixtures() {
        return testFixtures;
    }
}
