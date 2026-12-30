package io.micronaut.spring.docs.client;

import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@MicronautTest
class GreetingClientTest {

    @Inject
    GreetingClient client;

    @Test
    void testGet() {
        assertEquals(new Greeting(1, "Hello, Fred!"), client.greet("Fred"));
        assertEquals(new Greeting(1, "Hello, World!"), client.greet(null));
        assertEquals(new Greeting(5, "Hello, 5!"), client.greetById(5));
    }

    @Test
    void testPost() {
        assertEquals(new Greeting(2, "Hello, Fred!"), client.greetByPost(new Greeting(1, "Fred")));
    }

    @Test
    void testDelete() {
        var response = client.deleteGreeting("Bar");

        assertEquals(204, response.code());
        assertEquals("Bar", response.header("myHeader"));
    }
}
