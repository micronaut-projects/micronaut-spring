package io.micronaut.spring.docs.client;

// tag::class[]
import io.micronaut.http.HttpResponse;
import io.micronaut.http.client.annotation.Client;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Client("/")
public interface GreetingClient {

    @GetMapping("/greeting{?name}")
    Greeting greet(@RequestParam(required = false) String name);

    @GetMapping("/greeting/{id}")
    Greeting greetById(@PathVariable long id);

    @PostMapping("/greeting")
    Greeting greetByPost(@RequestBody Greeting greeting);

    @DeleteMapping("/greeting")
    HttpResponse<?> deleteGreeting(@RequestHeader(name = "myHeader", required = false) String myHeader);
}
// end::class[]
