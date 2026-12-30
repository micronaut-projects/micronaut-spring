package io.micronaut.spring.docs.client;

import io.micronaut.core.annotation.Introspected;

@Introspected
public record Greeting(long id, String content) {
}
