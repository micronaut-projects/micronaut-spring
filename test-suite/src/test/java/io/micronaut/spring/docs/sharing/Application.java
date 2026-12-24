package io.micronaut.spring.docs.sharing;

// tag::class[]
import org.springframework.context.annotation.Import;

@Import(MyConfiguration.class)
class Application {
}
// end::class[]
