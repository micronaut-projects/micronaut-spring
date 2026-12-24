plugins {
    groovy
    id("io.micronaut.build.internal.java-base")

}

// The shared configuration of the guide: a Spring library, so the Micronaut processors do not run for it
val library by sourceSets.creating

dependencies {
    "libraryImplementation"(platform(libs.boms.spring))
    "libraryImplementation"(libs.managed.spring.context)

    testImplementation(library.output)
    testAnnotationProcessor(projects.micronautSpringAnnotation)
    testAnnotationProcessor(projects.micronautSpringWebAnnotation)
    testAnnotationProcessor(mn.micronaut.inject.java)

    testCompileOnly(mn.micronaut.inject.groovy)

    testImplementation(projects.micronautSpring)
    testImplementation(projects.micronautSpringBoot)
    testImplementation(projects.micronautSpringContext)
    testImplementation(projects.micronautSpringWeb)
    testImplementation(mn.micronaut.http.client)
    testImplementation(mn.micronaut.http.server.netty)
    testImplementation(mn.micronaut.jackson.databind)
    testImplementation(mnTest.micronaut.test.junit5)
    testImplementation(mnTest.micronaut.test.spock)
    testRuntimeOnly(mnTest.junit.jupiter.engine)
    testRuntimeOnly(mnTest.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}
