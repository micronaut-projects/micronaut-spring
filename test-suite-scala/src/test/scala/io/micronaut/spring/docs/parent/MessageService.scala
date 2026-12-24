package io.micronaut.spring.docs.parent

import jakarta.inject.Singleton

@Singleton
class MessageService:

  def message: String = "Hello from Micronaut"
