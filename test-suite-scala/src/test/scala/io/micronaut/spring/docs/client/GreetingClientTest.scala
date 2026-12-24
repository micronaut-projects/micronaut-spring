package io.micronaut.spring.docs.client

import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

import scala.compiletime.uninitialized

@MicronautTest
class GreetingClientTest:

  @Inject
  var client: GreetingClient = uninitialized

  @Test
  def testGet(): Unit =
    assertEquals(Greeting(1, "Hello, Fred!"), client.greet("Fred"))
    assertEquals(Greeting(1, "Hello, World!"), client.greet(null))
    assertEquals(Greeting(5, "Hello, 5!"), client.greetById(5))

  @Test
  def testPost(): Unit =
    assertEquals(Greeting(2, "Hello, Fred!"), client.greetByPost(Greeting(1, "Fred")))

  @Test
  def testDelete(): Unit =
    val response = client.deleteGreeting("Bar")

    assertEquals(204, response.code())
    assertEquals("Bar", response.header("myHeader"))
