package io.micronaut.spring.web.annotation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileNotFoundException;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/exception-handler")
public class ExceptionHandlerController extends ExceptionHandlers {

    @GetMapping("/{type}")
    public String fail(@PathVariable String type) throws Exception {
        throw switch (type) {
            case "one" -> new IllegalStateException(type);
            case "member" -> new UnsupportedOperationException(type);
            case "no-value" -> new IllegalArgumentException(type);
            case "no-parameter" -> new ArithmeticException(type);
            case "several-first" -> new NoSuchElementException(type);
            case "several-second" -> new FileNotFoundException(type);
            case "status" -> new ConcurrentModificationException(type);
            case "inherited" -> new ArrayStoreException(type);
            case "entity" -> new TimeoutException(type);
            default -> new Exception(type);
        };
    }

    @ExceptionHandler(IllegalStateException.class)
    public String one(IllegalStateException e) {
        return "one: " + e.getMessage();
    }

    @ExceptionHandler(exception = UnsupportedOperationException.class)
    public String member(UnsupportedOperationException e) {
        return "member: " + e.getMessage();
    }

    @ExceptionHandler
    public String noValue(IllegalArgumentException e) {
        return "noValue: " + e.getMessage();
    }

    @ExceptionHandler(ArithmeticException.class)
    public String noParameter() {
        return "noParameter";
    }

    @ExceptionHandler({NoSuchElementException.class, FileNotFoundException.class})
    public String several(Exception e) {
        return "several: " + e.getMessage();
    }

    @ExceptionHandler(ConcurrentModificationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String status(ConcurrentModificationException e) {
        return "status: " + e.getMessage();
    }

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<String> entity(TimeoutException e) {
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body("entity: " + e.getMessage());
    }
}
