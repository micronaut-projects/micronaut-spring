package io.micronaut.spring.docs.parent

import io.micronaut.spring.context.MicronautApplicationContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.springframework.boot.builder.SpringApplicationBuilder

class ParentContextTest:

  @Test
  def testMicronautBeanInSpring(): Unit =
    // tag::parent[]
    val builder = SpringApplicationBuilder()
    val context = MicronautApplicationContext()
    context.start()
    val springContext = builder.parent(context)
      .sources(classOf[Application])
      .build()
      .run()
    // end::parent[]

    try
      assertSame(context, springContext.getParent)
      assertEquals("Hello from Micronaut", springContext.getBean(classOf[MessageService]).message)
    finally
      springContext.close()
      context.close()
