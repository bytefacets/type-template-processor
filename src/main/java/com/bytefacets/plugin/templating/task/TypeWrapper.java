package com.bytefacets.plugin.templating.task;

import static java.util.Objects.requireNonNull;

public final class TypeWrapper {
    private final PhiloType type;
    private final String declaration;
    private final String cast;
    private final String arrayCast;
    private final String javaType;
    private final String arrayType;

    private TypeWrapper(final PhiloType type, final String genericParamName) {
        this.type = requireNonNull(type, "type");

        if (type.equals(PhiloType.Generic)) {
            this.declaration = "<" + genericParamName + ">";
            this.cast = "(" + genericParamName + ")";
            this.arrayCast = "(" + genericParamName + "[])";
            this.javaType = genericParamName;
            this.arrayType = "Object";
        } else {
            this.declaration = "";
            this.cast = "";
            this.arrayCast = "";
            this.javaType = type.getJavaType();
            this.arrayType = type.getArrayType();
        }
    }

    static TypeWrapper singleType(final PhiloType type) {
        return new TypeWrapper(type, "T");
    }

    static TypeWrapper keyType(final PhiloType type) {
        return new TypeWrapper(type, "K");
    }

    static TypeWrapper valueType(final PhiloType type) {
        return new TypeWrapper(type, "V");
    }

    public String getName() {
        return type.name();
    }

    public String getJavaType() {
        return javaType;
    }

    public String getArrayType() {
        return arrayType;
    }

    public String getCast() {
        return cast;
    }

    public String getArrayCast() {
        return arrayCast;
    }

    public String getDeclaration() {
        return declaration;
    }

    public boolean isGeneric() {
        return type.isGeneric();
    }
}
