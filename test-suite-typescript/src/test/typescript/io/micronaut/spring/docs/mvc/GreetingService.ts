// tag::class[]
import { Value } from "java:org.springframework.beans.factory.annotation";
import { Service } from "java:org.springframework.stereotype";

@Service
export class GreetingService {

    constructor(@Value("${greeting.template:Hello}") private readonly template: string) {
    }

    greet(name: string): string {
        return `${this.template}, ${name}!`;
    }
}
// end::class[]
