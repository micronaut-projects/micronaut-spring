package io.micronaut.spring.docs.sharing;

import io.micronaut.context.ApplicationContext;
import io.micronaut.inject.qualifiers.Qualifiers;
import io.micronaut.spring.docs.sharing.MyConfiguration.MyBean;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SharedConfigurationTest {

    @Test
    void testConfigurationInMicronaut() {
        try (var context = ApplicationContext.run()) {
            assertEquals("another", context.getBean(MyBean.class, Qualifiers.byName("another")).getName());
            assertEquals(Set.of("default", "another"),
                context.getBeansOfType(MyBean.class).stream().map(MyBean::getName).collect(Collectors.toSet()));
        }
    }

    @Test
    void testConfigurationImportedInSpring() {
        try (var context = new AnnotationConfigApplicationContext(Application.class)) {
            assertEquals("default", context.getBean(MyBean.class).getName());
            assertEquals("another", context.getBean("another", MyBean.class).getName());
        }
    }
}
