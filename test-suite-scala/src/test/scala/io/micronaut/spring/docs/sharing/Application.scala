package io.micronaut.spring.docs.sharing

// tag::class[]
import org.springframework.context.annotation.Import

@Import(Array(classOf[MyConfiguration]))
class Application
// end::class[]
