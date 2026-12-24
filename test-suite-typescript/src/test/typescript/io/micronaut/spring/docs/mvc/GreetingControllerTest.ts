import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Greeting } from "./Greeting";
import { GreetingClient } from "./GreetingClient";

@MicronautTest
@Property({ name: "greeting.template", value: "Hi" })
export class GreetingControllerTest {

    @Inject private client!: GreetingClient;

    @Test
    async testRequestParam(): Promise<void> {
        Assertions.assertEquals("Hi, Fred!", (await this.client.greet("Fred")).content);
        Assertions.assertEquals("Hi, World!", (await this.client.greet(null)).content);
    }

    @Test
    async testPathVariable(): Promise<void> {
        const greeting = await this.client.greetById(7);
        Assertions.assertEquals("7 Hi, 7!", `${greeting.id} ${greeting.content}`);
    }

    @Test
    async testRequestBody(): Promise<void> {
        const greeting = await this.client.greetByPost(new Greeting(1, "Fred"));
        Assertions.assertEquals("2 Hi, Fred!", `${greeting.id} ${greeting.content}`);
    }

    @Test
    async testResponseEntity(): Promise<void> {
        const response = await this.client.deletePost("foo");
        Assertions.assertEquals(204, response.code());
        Assertions.assertEquals("foo", response.header("myHeader"));
    }
}
