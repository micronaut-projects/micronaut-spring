package io.micronaut.spring.docs.client

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class GreetingController:

  @GetMapping(Array("/greeting"))
  def greeting(@RequestParam(value = "name", defaultValue = "World") name: String): Greeting =
    Greeting(1, s"Hello, $name!")

  @GetMapping(Array("/greeting/{id}"))
  def greetingById(@PathVariable id: Long): Greeting =
    Greeting(id, s"Hello, $id!")

  @PostMapping(Array("/greeting"))
  def greetingByPost(@RequestBody greeting: Greeting): Greeting =
    Greeting(greeting.id + 1, s"Hello, ${greeting.content}!")

  @DeleteMapping(Array("/greeting"))
  def deleteGreeting(@RequestHeader(name = "myHeader", required = false) myHeader: String): ResponseEntity[?] =
    ResponseEntity.status(HttpStatus.NO_CONTENT).header("myHeader", myHeader).build()
