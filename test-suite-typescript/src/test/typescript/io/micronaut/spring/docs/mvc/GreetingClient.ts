import { HttpResponse } from "java:io.micronaut.http";
import { Client } from "java:io.micronaut.http.client.annotation";
import { DeleteMapping, GetMapping, PathVariable, PostMapping, RequestBody, RequestHeader, RequestParam } from "java:org.springframework.web.bind.annotation";
import { provided } from "micronaut";
import type { long } from "micronaut";
import { Greeting } from "./Greeting";

@Client("/")
export abstract class GreetingClient {
    @GetMapping("/greeting{?name}")
    greet(@RequestParam({ required: false }) name: string | null): Promise<Greeting> {
        return provided();
    }

    @GetMapping("/greeting/{id}")
    greetById(@PathVariable id: long): Promise<Greeting> {
        return provided();
    }

    @PostMapping("/greeting")
    greetByPost(@RequestBody greeting: Greeting): Promise<Greeting> {
        return provided();
    }

    @DeleteMapping("/greeting")
    deletePost(@RequestHeader("myHeader") myHeader: string): Promise<HttpResponse<any>> {
        return provided();
    }
}
