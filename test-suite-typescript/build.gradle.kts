plugins {
    `java-library`
    id("io.micronaut.build.internal.java-base")
    id("io.micronaut.build.internal.typescript")
}

repositories {
    mavenCentral()
}

dependencies {
    typescriptCompiler(projects.micronautSpringAnnotation)
    typescriptCompiler(projects.micronautSpringWebAnnotation)

    testImplementation(platform(libs.boms.spring))
    testImplementation("io.micronaut:micronaut-context-typescript")
    testImplementation(projects.micronautSpringWeb)
    testImplementation(mn.micronaut.http.client)
    testImplementation(mn.micronaut.http.server.netty)
    testImplementation(mn.micronaut.jackson.databind)
    testImplementation(mnTest.micronaut.test.junit5)

    testRuntimeOnly(mnTest.junit.jupiter.engine)
    testRuntimeOnly(mnTest.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}
