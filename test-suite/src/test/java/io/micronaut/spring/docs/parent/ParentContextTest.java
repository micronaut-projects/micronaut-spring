package io.micronaut.spring.docs.parent;

import io.micronaut.spring.context.MicronautApplicationContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ParentContextTest {

    @Test
    void testMicronautBeanInSpring() {
        // tag::parent[]
        var builder = new SpringApplicationBuilder();
        var context = new MicronautApplicationContext();
        context.start();
        var springContext = builder.parent(context)
            .sources(Application.class)
            .build()
            .run();
        // end::parent[]

        try (context; springContext) {
            assertSame(context, springContext.getParent());
            assertEquals("Hello from Micronaut", springContext.getBean(MessageService.class).getMessage());
        }
    }
}
