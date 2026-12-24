package io.micronaut.spring.docs.client

import io.micronaut.core.annotation.Introspected

import scala.beans.BeanProperty

@Introspected
case class Greeting(@BeanProperty id: Long, @BeanProperty content: String)
