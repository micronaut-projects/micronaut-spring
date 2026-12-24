package io.micronaut.spring.docs.client

// tag::class[]
import io.micronaut.http.HttpResponse
import io.micronaut.http.client.annotation.Client
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam

@Client("/")
trait GreetingClient:

  @GetMapping(Array("/greeting{?name}"))
  def greet(@RequestParam(required = false) name: String): Greeting

  @GetMapping(Array("/greeting/{id}"))
  def greetById(@PathVariable id: Long): Greeting

  @PostMapping(Array("/greeting"))
  def greetByPost(@RequestBody greeting: Greeting): Greeting

  @DeleteMapping(Array("/greeting"))
  def deleteGreeting(@RequestHeader(name = "myHeader", required = false) myHeader: String): HttpResponse[?]
// end::class[]
