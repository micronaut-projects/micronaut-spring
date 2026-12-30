package io.micronaut.spring.docs.client;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {

    @GetMapping("/greeting")
    public Greeting greeting(@RequestParam(value = "name", defaultValue = "World") String name) {
        return new Greeting(1, "Hello, " + name + "!");
    }

    @GetMapping("/greeting/{id}")
    public Greeting greetingById(@PathVariable long id) {
        return new Greeting(id, "Hello, " + id + "!");
    }

    @PostMapping("/greeting")
    public Greeting greetingByPost(@RequestBody Greeting greeting) {
        return new Greeting(greeting.id() + 1, "Hello, " + greeting.content() + "!");
    }

    @DeleteMapping("/greeting")
    public ResponseEntity<?> deleteGreeting(@RequestHeader(name = "myHeader", required = false) String myHeader) {
        return ResponseEntity.status(HttpStatus.NO_CONTENT).header("myHeader", myHeader).build();
    }
}
