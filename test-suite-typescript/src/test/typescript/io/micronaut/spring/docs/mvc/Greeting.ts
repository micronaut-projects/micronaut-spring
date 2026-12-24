import { Introspected } from "java:io.micronaut.core.annotation";
import type { long } from "micronaut";

@Introspected
export class Greeting {
    constructor(readonly id: long, readonly content: string) {
    }
}
