// tag::class[]
import { DeleteMapping, GetMapping, PathVariable, PostMapping, RequestBody, RequestHeader, RequestParam, RestController } from "java:org.springframework.web.bind.annotation";
import { HttpStatus, ResponseEntity } from "java:org.springframework.http";
import type { long } from "micronaut";
import { Greeting } from "./Greeting";
import { GreetingService } from "./GreetingService";

@RestController
export class GreetingController {

    constructor(private readonly greetingService: GreetingService) { // <1>
    }

    @GetMapping("/greeting")
    greeting(@RequestParam({ value: "name", defaultValue: "World" }) name: string): Greeting {
        return new Greeting(1, this.greetingService.greet(name));
    }

    @GetMapping("/greeting/{id}")
    async greetingById(@PathVariable id: long): Promise<Greeting> { // <2>
        return new Greeting(id, this.greetingService.greet(String(id)));
    }

    @PostMapping("/greeting")
    greetingByPost(@RequestBody greeting: Greeting): Greeting {
        return new Greeting(greeting.id + 1, this.greetingService.greet(greeting.content));
    }

    @DeleteMapping("/greeting")
    deleteGreeting(@RequestHeader("myHeader") myHeader: string): ResponseEntity<any> { // <3>
        return ResponseEntity.status(HttpStatus.NO_CONTENT).header("myHeader", myHeader).build();
    }
}
// end::class[]
