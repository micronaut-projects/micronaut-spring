plugins {
    scala
    id("io.micronaut.build.internal.java-base")
}

val scalaLibraryVersion = libs.versions.scala.get()

// The shared configuration of the guide: a Spring library, so the Micronaut processors do not run for it
val library by sourceSets.creating

dependencies {
    // The compiler plugin does the work of the annotation processor. It is published once per full Scala version.
    scalaCompilerPlugins(libs.micronaut.inject.scala)

    "libraryImplementation"(platform(libs.boms.spring))
    "libraryImplementation"(libs.managed.spring.context)
    "libraryImplementation"(libs.scala3.library)

    testCompileOnly(projects.micronautSpringAnnotation)
    testCompileOnly(projects.micronautSpringWebAnnotation)

    testImplementation(library.output)
    testImplementation(libs.scala3.library)
    testImplementation(projects.micronautSpringBoot)
    testImplementation(projects.micronautSpringContext)
    testImplementation(projects.micronautSpringWeb)
    testImplementation(mn.micronaut.http.client)
    testImplementation(mn.micronaut.http.server.netty)
    testImplementation(mn.micronaut.jackson.databind)
    testImplementation(mnTest.micronaut.test.junit5)
    testRuntimeOnly(libs.micronaut.runtime.scala)
    testRuntimeOnly(mnTest.junit.jupiter.engine)
    testRuntimeOnly(mnTest.junit.platform.launcher)
}

// The compiler plugin runs processors from the compile classpath, so they need their runtime dependencies there, and
// jars rather than classes directories, because they are found through META-INF/services
configurations.testCompileClasspath {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }
}

// Gradle derives the compiler from the scala3-library on the classpath, and the compiler plugin only works with the
// Scala version it was built for, so no dependency may change that version. The zinc configuration holds the
// incremental compiler of Gradle, which needs Scala 2.13.
configurations.configureEach {
    if (name != "zinc") {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.scala-lang") {
                useVersion(scalaLibraryVersion)
            }
        }
    }
}

tasks.withType<ScalaCompile>().configureEach {
    // Without this Gradle asks for Java 8 bytecode, which Scala 3.9 rejects
    scalaCompileOptions.additionalParameters = listOf("-release:25")
    // The compiler plugin uses the javax.lang.model API, which the compiler process does not always load by itself
    scalaCompileOptions.forkOptions.jvmArgs = listOf("--add-modules=java.compiler")
}

tasks.test {
    useJUnitPlatform()
}
