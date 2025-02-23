package com.bytefacets.plugin.templating;


import org.gradle.api.plugins.ExtensionAware;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Nested;

public abstract class TemplateProcessorSpec implements ExtensionAware {

    @Input
    public abstract Property<String> getGroup();

    public void group(final String group) {
        getGroup().set(group);
    }

    @Nested
    public abstract TemplateScopeSpec getMain();

    @Nested
    public abstract TemplateScopeSpec getTest();

    @Nested
    public abstract TemplateScopeSpec getTestFixtures();
}
