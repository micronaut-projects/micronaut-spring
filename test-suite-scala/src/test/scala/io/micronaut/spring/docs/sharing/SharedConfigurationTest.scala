package io.micronaut.spring.docs.sharing

import io.micronaut.context.ApplicationContext
import io.micronaut.inject.qualifiers.Qualifiers
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.AnnotationConfigApplicationContext

import scala.jdk.CollectionConverters.*
import scala.util.Using

class SharedConfigurationTest:

  @Test
  def testConfigurationInMicronaut(): Unit =
    Using.resource(ApplicationContext.run()): context =>
      assertEquals("another", context.getBean(classOf[MyBean], Qualifiers.byName("another")).name)
      assertEquals(Set("default", "another"), context.getBeansOfType(classOf[MyBean]).asScala.map(_.name).toSet)

  @Test
  def testConfigurationImportedInSpring(): Unit =
    Using.resource(AnnotationConfigApplicationContext(classOf[Application])): context =>
      assertEquals("default", context.getBean(classOf[MyBean]).name)
      assertEquals("another", context.getBean("another", classOf[MyBean]).name)
