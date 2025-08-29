# Byte Facets Type Template Gradle Plugin

This plugin processes a collection of freemarker files and generates
java source code files for the configured types. It will process files
in main, test, and testFixtures directories. 

### Template Placement
Freemarker files should go in the following locations:
```text
project-or-module-root
  - src
     - main
        - generated  (<--source generated here)
        - java
        - resources
        - templates  (<--freemarker templates here)
     - test
        - generated  (<--source generated here)
        - java
        - resources
        - templates  (<--freemarker templates here)
     - testFixtures
        - generated  (<--source generated here)
        - java
        - resources
        - templates  (<--freemarker templates here)       
```

### Template Naming
There are 3 styles of file naming:
1. `Key` : single-typed files, e.g. sets, lists
   - `KeySet.ftl` generates ByteSet.java, ShortSet.java, IntSet.java, etc.  
2. `Key` and `Value` : dual-typed files, e.g. maps
   - `KeyValueMap.ftl` generates ByteByteMapSet.java, ByteShortMap.java, ByteIntMap.java, etc.
3. `AllTypes` : all types, e.g. factories or providers that operate over all types
   -  `AllTypes_ThingFactory.ftl` will generate ThingFactory.java

### Template Authoring
#### The Template Context
| Freemarker                 | Functionality                                                                                                                                           |
|:---------------------------|:--------------------------------------------------------------------------------------------------------------------------------------------------------|
| `${type.declaredGenerics}` | Gives you `<T>` when Generic, otherwise ""                                                                                                              |
| `${type.cast}`             | Gives you `(int)`, `(long)`, etc or `(T)` when Generic. Usually used for return types                                                                   | 
| `${type.arrayCast}`        | Gives you `(int[])` or `(long[])`, etc or `(T[])` when Generic. Usually used for return types                                                           | 
| `${type.javaType}`         | Gives you `int` or `long` or `T` when Generic. Used for fields or variables.                                                                            |
| `${type.arrayType}`        | Gives you `int` or `long` or `Object` when Generic. Used for array declarations or internal variables.                                                  |
| `${type.instanceGenerics}` | Gives you `<T>` when Generic, otherwise `""`                                                                                                            |
| `${generics}`              | Same as `${declaredGenerics}`                                                                                                                           |
| `${declaredGenerics}`      | Gives you `""` when only using primitives, `<T>` when using a Key Template and Generic, and `<K>`, `<V>`, or `<K, V>` when using the KeyValue Template. | 
| `${instanceGenerics}`      | Gives you `""` when only using primitives, `<Object>` when using one Generic, or `<Object, Object>` when using two Generics in the KeyValue Template.   |

In the KeyValue templates, you'll get `key` and `value` instead of `type`.


#### Key Templates
In this style of template, the type will be available in the context at `${type}`.
A typical usage for a file would include something like:

```text
import com.bytefacets.collections.types.${type.name}Type;

/**
 * An indexed set of ${type.javaType}
 */
public class ${type.name}IndexedSet${generics} extends Base${type.name}Index${generics} {
    public ${type.name}IndexedSet(int initialCapacity) {
```
which produces
```java
import com.bytefacets.collections.types.IntType;

/**
 * An indexed set of int
 */
public class IntIndexedSet extends BaseIntIndex {
    public IntIndexedSet(int initialCapacity) {
        super(initialCapacity, DEFAULT_LOAD_FACTOR);
    }
```
and
```java
/**
 * An indexed set of T
 */
public class GenericIndexedSet<T> extends BaseGenericIndex<T> {
    public GenericIndexedSet(int initialCapacity) {
        super(initialCapacity, DEFAULT_LOAD_FACTOR);
    }
```
See TypeWrapper.java for more details.

#### KeyValue Templates
The template context gets mainly `${key}` and `${value}` objects.
```text
/**
 * A hash map associating ${key.javaType} keys and ${value.javaType} values.
 */
<#if generics != "">@SuppressWarnings("unchecked")</#if>
public class ${key.name}${value.name}IndexedMap${generics} extends Base${key.name}Index${key.declaration}{
    private ${value.arrayType}[] values;
    
    public ${key.name}${value.name}IndexedMap(final int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    public ${key.name}${value.name}IndexedMap(final int initialCapacity, final double loadFactor) {
        super(initialCapacity, loadFactor);
        values = ${value.name}Array.create(capacity);
    }
```
produced
```java

/**
 * A hash map associating int keys and V values.
 */
@SuppressWarnings("unchecked")
public class IntGenericIndexedMap<V> extends BaseIntIndex{
    private Object[] values;
    
    public IntGenericIndexedMap(final int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    public IntGenericIndexedMap(final int initialCapacity, final double loadFactor) {
        super(initialCapacity, loadFactor);
        values = GenericArray.create(capacity);
    }
```

#### AllTypes Templates
Example template in [AllTypes_SumFactory.ftl](https://github.com/bytefacets/spinel/blob/main/spinel/src/main/templates/com/bytefacets/spinel/groupby/lib/AllTypes_SumFactory.ftl)
```text
<#list types as type>
import com.bytefacets.spinel.schema.${type.name}Field;
</#list>

@SuppressWarnings("cast")
public final class SumFactory {
    private SumFactory() {}

<#list types as type>
<#if type.name != "String" && type.name != "Generic" && type.name != "Bool" && type.name != "Char">
    public static AggregationFunction sumTo${type.name}(final String inputFieldName, final String sumFieldName) {
        return ${type.name}Aggregation.${type.name?lower_case}Aggregation(
            inputFieldName, sumFieldName, (total, oldValue, newValue) -> (${type.arrayType})(total - oldValue + newValue));
    }
</#if>
</#list>
}
```
Produces
```java
import com.bytefacets.spinel.schema.BoolField;
import com.bytefacets.spinel.schema.ByteField;
import com.bytefacets.spinel.schema.CharField;
import com.bytefacets.spinel.schema.ShortField;
import com.bytefacets.spinel.schema.IntField;
import com.bytefacets.spinel.schema.LongField;
import com.bytefacets.spinel.schema.FloatField;
import com.bytefacets.spinel.schema.DoubleField;
import com.bytefacets.spinel.schema.StringField;
import com.bytefacets.spinel.schema.GenericField;

@SuppressWarnings("cast")
public final class SumFactory {
    private SumFactory() {}

    public static AggregationFunction sumToByte(final String inputFieldName, final String sumFieldName) {
        return ByteAggregation.byteAggregation(
            inputFieldName, sumFieldName, (total, oldValue, newValue) -> (byte)(total - oldValue + newValue));
    }
    public static AggregationFunction sumToShort(final String inputFieldName, final String sumFieldName) {
        return ShortAggregation.shortAggregation(
            inputFieldName, sumFieldName, (total, oldValue, newValue) -> (short)(total - oldValue + newValue));
    }
    public static AggregationFunction sumToInt(final String inputFieldName, final String sumFieldName) {
        return IntAggregation.intAggregation(
            inputFieldName, sumFieldName, (total, oldValue, newValue) -> (int)(total - oldValue + newValue));
    }
    public static AggregationFunction sumToLong(final String inputFieldName, final String sumFieldName) {
        return LongAggregation.longAggregation(
            inputFieldName, sumFieldName, (total, oldValue, newValue) -> (long)(total - oldValue + newValue));
    }
    public static AggregationFunction sumToFloat(final String inputFieldName, final String sumFieldName) {
        return FloatAggregation.floatAggregation(
            inputFieldName, sumFieldName, (total, oldValue, newValue) -> (float)(total - oldValue + newValue));
    }
    public static AggregationFunction sumToDouble(final String inputFieldName, final String sumFieldName) {
        return DoubleAggregation.doubleAggregation(
            inputFieldName, sumFieldName, (total, oldValue, newValue) -> (double)(total - oldValue + newValue));
    }
}
```

### Plugin Declaration
Here is an example. There are cases where you may want to exclude some output.
Add the file that would be produced the list of `excludedFiles`.
```kotlin
plugins {
    id("com.bytefacets.template_processor") version "0.8.0"
}
apply(plugin = "com.bytefacets.template_processor")
template_processor {
   main {
      excludedFiles.set(listOf(
         "BoolThingIWantToExclude.java",
         "AnotherBoolThing.java"))
   }
   test {
      excludedFiles.set(listOf(
         "BoolThingIWantToExcludeTest.java",
         "AnotherBoolThing.java"))
   }
   testFixtures {
      excludedFiles.set(listOf("BoolThingHelper.java"))
   }
}
```

### Notes About Generated Source
These templates are core to the Bytefacets Collections and Spinel libraries. There are some crucial classes
in the Collections library which help to develop the templates which this processor will ultimately operate on,
namely the [`*Array` classes](https://github.com/bytefacets/collections/blob/main/collections/src/main/templates/com/bytefacets/collections/arrays/KeyArray.ftl)
and the [`*Type` classes](https://github.com/bytefacets/collections/tree/main/collections/src/main/java/com/bytefacets/collections/types).

They are named so that they will fit in with the type names in this template processor. This hides the 
details of array creation, default values, and more. Especially useful for tests
are the casting and boxing methods in the Type classes, which allow you to write test templates
using ints, but have them coerced into other types like bytes, booleans, doubles, Strings, etc. 

