plugins {
    java
    `java-gradle-plugin`
    id("com.github.spotbugs") version "6.0.25"                  // https://mvnrepository.com/artifact/com.github.spotbugs/spotbugs-gradle-plugin
    id("com.diffplug.spotless") version "6.19.0"                 // https://mvnrepository.com/artifact/com.diffplug.spotless/spotless-plugin-gradle
    id("pl.allegro.tech.build.axion-release") version "1.15.4"  // https://mvnrepository.com/artifact/pl.allegro.tech.build.axion-release/pl.allegro.tech.build.axion-release.gradle.plugin?repo=gradle-plugins

}

gradle.startParameter.showStacktrace = ShowStacktrace.ALWAYS

project.version = "0.0.3" //scmVersion.version
//project.version = scmVersion.version

apply(plugin = "idea")
apply(plugin = "java")
apply(plugin = "checkstyle")
apply(plugin = "com.diffplug.spotless")
apply(plugin = "com.github.spotbugs")
apply(plugin = "maven-publish")

group = "com.bytefacets"

gradlePlugin {
    plugins {
        create("template_processor") {
            id = "com.bytefacets.template_processor"
            implementationClass = "com.bytefacets.plugin.templating.TypeTemplateProcessorPlugin"
        }
    }
}

java {
    withSourcesJar()

    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
    google()
    gradlePluginPortal()
    maven {
        url = uri("https://repo.gradle.org/gradle/libs-releases-local")
    }
}

sourceSets {
    test {
        java {
            srcDir(layout.projectDirectory.dir("src/test/generated"))
        }
    }
}



extra.apply {
    set("guavaVersion", "31.0.1-jre")
    set("jacksonVersion", "2.18.2")
    set("spotbugsVersion", "4.8.6")
    set("findbugsVersion", "4.7.3")
    set("log4jVersion", "2.17.0")
    set("jsonSchemaVersion", "1.0.39")
    set("testFxJunitVersion", "4.0.16-alpha")
    set("testFxMonocleVersion", "jdk-12.0.1+2")
}

val spotbugsVersion: String by extra
val findbugsVersion: String by extra
val guavaVersion: String by extra
val log4jVersion : String by extra
val junitVersion = "5.7.0"
val hamcrestVersion = "2.2"
val mockitoVersion = "3.12.4"
val junitPioneerVersion = "0.9.0"

dependencies {
    spotbugs("com.github.spotbugs:spotbugs:${spotbugsVersion}")
    implementation("com.github.spotbugs:spotbugs-annotations:${findbugsVersion}")
    implementation("org.freemarker:freemarker:2.3.32")
    compileOnly("org.gradle:gradle-tooling-api:3.0")
    //runtimeOnly("org.gradle:gradle-core:3.0")

    testImplementation(gradleTestKit())
    testImplementation("org.gradle:gradle-tooling-api:3.0")
    testImplementation("org.mockito:mockito-junit-jupiter:${mockitoVersion}")
    testImplementation("org.hamcrest:hamcrest:${hamcrestVersion}")
    testImplementation("com.google.guava:guava-testlib:${guavaVersion}")
    testImplementation("org.junit.jupiter:junit-jupiter-api:${junitVersion}")
    testImplementation("org.junit.jupiter:junit-jupiter-params:${junitVersion}")
    testImplementation("org.junit-pioneer:junit-pioneer:${junitPioneerVersion}")

    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:${junitVersion}")
    testRuntimeOnly("org.apache.logging.log4j:log4j-slf4j-impl:${log4jVersion}")
}

tasks.compileJava {
    options.compilerArgs.add("-Xlint:all,-serial,-requires-automatic,-requires-transitive-automatic,-module")
    options.compilerArgs.add("-Werror")
}

tasks.test {
    useJUnitPlatform()
    setForkEvery(1)
    maxParallelForks = 4
    testLogging {
        showStandardStreams = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showCauses = true
        showExceptions = true
        showStackTraces = true
    }
}

spotless {
    java {
        target( "src/main/java/**/*.java", "src/test/java/**/*.java")
        googleJavaFormat("1.25.2").aosp()
        indentWithSpaces()
        importOrder()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
        toggleOffOn("formatting:off", "formatting:on")
    }
}

spotbugs {
    showProgress.set(true)
    if(file("config/spotbugs/exclude.xml").exists()) {
        excludeFilter.set(file("config/spotbugs/exclude.xml"))
    }

    tasks.spotbugsMain {
        reports.create("html") {
            enabled = true
            setStylesheet("fancy-hist.xsl")
        }
    }
    tasks.spotbugsTest {
        reports.create("html") {
            enabled = true
            setStylesheet("fancy-hist.xsl")
        }
    }
}

tasks.jar {
    archiveBaseName.set(rootProject.name)
}

configure<PublishingExtension> {
    publications {
        repositories {
            mavenLocal()
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/byte-facets/template-processor-plugin")
                credentials {
                    username = project.findProperty("gpr.user") as String? ?: System.getenv("USERNAME")
                    password = project.findProperty("gpr.key") as String? ?: System.getenv("TOKEN")
                }
            }
        }
//        create<MavenPublication>("maven") {
//            from(components["java"])
//        }
    }
}

tasks.register("pre") {
    dependsOn("spotlessCheck", "spotlessApply")
}

tasks.register("preClean") {
    dependsOn("clean", "pre")
}

tasks.register("checkstyle") {
    dependsOn("checkstyleMain", "checkstyleTest")
}

tasks.register("spotbugs") {
    dependsOn("spotbugsMain", "spotbugsTest")
}

tasks.register("static") {
    dependsOn("checkstyle", "spotbugs")
}

tasks.register<DependencyReportTask>("allDeps")
