package io.micronaut.spring.docs.parent;

import jakarta.inject.Singleton;

@Singleton
public class MessageService {

    public String getMessage() {
        return "Hello from Micronaut";
    }
}
