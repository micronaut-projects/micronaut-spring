package io.micronaut.spring.docs.sharing

// tag::class[]
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary

class MyBean(val name: String)

@Configuration
class MyConfiguration:

  @Bean
  @Primary
  def myBean(): MyBean = MyBean("default")

  @Bean(Array("another"))
  def anotherBean(): MyBean = MyBean("another")
// end::class[]
