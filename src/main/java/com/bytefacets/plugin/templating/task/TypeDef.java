package com.bytefacets.plugin.templating.task;

import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapper;
import freemarker.template.DefaultObjectWrapperBuilder;
import freemarker.template.SimpleHash;
import freemarker.template.TemplateHashModel;
import freemarker.template.TemplateModelException;

public enum TypeDef {
    Bool,
    Byte,
    Char,
    Short,
    Int,
    Long,
    Float,
    Double,
    String,
    Generic;
    private final String javaType;
    private final String arrayType;

    private static final DefaultObjectWrapper wrapper;

    static {
        final DefaultObjectWrapperBuilder builder =
                new DefaultObjectWrapperBuilder(Configuration.VERSION_2_3_21);
        // Set desired BeansWrapper configuration properties:
        builder.setUseModelCache(true);
        builder.setExposeFields(true);
        wrapper = builder.build();
    }

    TypeDef() {
        this.javaType = toType(name(), "T");
        this.arrayType = toArrayType(name());
    }

    public String getTypeName() {
        return name();
    }

    String getJavaType() {
        return javaType;
    }

    String getArrayType() {
        return arrayType;
    }

    public boolean isGeneric() {
        return equals(Generic);
    }

    private String toType(final String name, final String genericName) {
        return switch (name) {
            case "Bool" -> "boolean";
            case "String" -> "String";
            case "Generic" -> genericName;
            default -> Character.toLowerCase(name.charAt(0)) + name.substring(1);
        };
    }

    private String toArrayType(final String name) {
        return switch (name) {
            case "Bool" -> "boolean";
            case "String" -> "String";
            case "Generic" -> "Object";
            default -> Character.toLowerCase(name.charAt(0)) + name.substring(1);
        };
    }

    TemplateHashModel createTemplateData() {
        final SimpleHash hash = new SimpleHash(wrapper);
        try {
            hash.put("type", wrapper.wrap(TypeWrapper.singleType(this)));
            if (isGeneric()) {
                hash.put("generics", "<T>");
                hash.put("declaredGenerics", "<T>");
                hash.put("instanceGenerics", "<Object>");
            } else {
                hash.put("generics", "");
                hash.put("declaredGenerics", "");
                hash.put("instanceGenerics", "");
            }
        } catch (TemplateModelException e) {
            throw new RuntimeException(e);
        }
        return hash;
    }

    static TemplateHashModel createKeyValueTemplateData(final TypeDef key, final TypeDef val) {
        final SimpleHash hash = new SimpleHash(wrapper);
        try {
            hash.put("key", wrapper.wrap(TypeWrapper.keyType(key)));
            hash.put("value", wrapper.wrap(TypeWrapper.valueType(val)));
            if (key.isGeneric() && val.isGeneric()) {
                hash.put("generics", "<K, V>");
                hash.put("declaredGenerics", "<K, V>");
                hash.put("instanceGenerics", "<Object, Object>");
            } else if (key.isGeneric()) {
                hash.put("generics", "<K>");
                hash.put("declaredGenerics", "<K>");
                hash.put("instanceGenerics", "<Object>");
            } else if (val.isGeneric()) {
                hash.put("generics", "<V>");
                hash.put("declaredGenerics", "<V>");
                hash.put("instanceGenerics", "<Object>");
            } else {
                hash.put("generics", "");
                hash.put("declaredGenerics", "");
                hash.put("instanceGenerics", "");
            }
        } catch (TemplateModelException e) {
            throw new RuntimeException(e);
        }
        return hash;
    }
}
