package io.micronaut.spring.web.annotation;

import org.springframework.web.bind.annotation.ExceptionHandler;

public abstract class ExceptionHandlers {

    @ExceptionHandler(ArrayStoreException.class)
    public String inherited(ArrayStoreException e) {
        return "inherited: " + e.getMessage();
    }
}
