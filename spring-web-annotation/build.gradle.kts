plugins {
    id("io.micronaut.build.internal.spring-module")
}

dependencies {
    api(projects.micronautSpringAnnotation)
    api(mn.micronaut.core.processor)
    api(mn.micronaut.http)

    testImplementation(mn.micronaut.inject.java)
    testImplementation(libs.spring.web)
}
