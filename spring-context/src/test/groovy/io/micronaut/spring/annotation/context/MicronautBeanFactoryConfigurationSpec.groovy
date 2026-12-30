/*
 * Copyright 2017-2019 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.spring.annotation.context

import tools.jackson.databind.ObjectMapper
import io.micronaut.context.ApplicationContext
import io.micronaut.spring.context.MicronautApplicationContext
import jakarta.inject.Named
import jakarta.inject.Singleton
import org.springframework.beans.factory.NoSuchBeanDefinitionException
import org.springframework.core.ParameterizedTypeReference
import spock.lang.Specification

import java.util.function.Supplier

class MicronautBeanFactoryConfigurationSpec extends Specification {

    void "test exclude bean types"() {
        given:
        MicronautApplicationContext applicationContext = new MicronautApplicationContext(
            ApplicationContext.builder()
                .properties("micronaut.spring.context.bean-excludes": [ObjectMapper])
        )
        applicationContext.start()

        when:
        applicationContext.getBean(ObjectMapper)

        then:
        thrown(NoSuchBeanDefinitionException)

        and:
        !applicationContext.getBeanNamesForType(ObjectMapper)
        !applicationContext.getBeansOfType(ObjectMapper)
    }

    void "test exclude bean types - by name and parameterized type"() {
        given:
        MicronautApplicationContext applicationContext = new MicronautApplicationContext(
            ApplicationContext.builder()
                .properties("micronaut.spring.context.bean-excludes": [Supplier])
        )
        applicationContext.start()
        applicationContext.beanFactory.registerSingleton("supplier", { "supplied" } as Supplier<String>)

        when:
        applicationContext.getBean("supplier", new ParameterizedTypeReference<Supplier<String>>() {})

        then:
        thrown(NoSuchBeanDefinitionException)

        cleanup:
        applicationContext.close()
    }

    void "test bean by Micronaut name and parameterized type"() {
        given:
        MicronautApplicationContext applicationContext = new MicronautApplicationContext()
        applicationContext.start()

        expect:
        applicationContext.getBean("excludable", new ParameterizedTypeReference<Supplier<String>>() {}).get() == "supplied"

        cleanup:
        applicationContext.close()
    }

    void "test exclude bean types - excluded implementation by Micronaut name and parameterized type"() {
        given:
        MicronautApplicationContext applicationContext = new MicronautApplicationContext(
            ApplicationContext.builder()
                .properties("micronaut.spring.context.bean-excludes": [ExcludableSupplier])
        )
        applicationContext.start()

        when:
        applicationContext.getBean("excludable", new ParameterizedTypeReference<Supplier<String>>() {})

        then:
        thrown(NoSuchBeanDefinitionException)

        cleanup:
        applicationContext.close()
    }

    @Singleton
    @Named("excludable")
    static class ExcludableSupplier implements Supplier<String> {
        @Override
        String get() {
            return "supplied"
        }
    }

    void "test exclude bean types - no excludes"() {
        given:
        MicronautApplicationContext applicationContext = new MicronautApplicationContext(
        )
        applicationContext.start()

        expect:
        applicationContext.getBean(ObjectMapper)
        applicationContext.getBeanNamesForType(ObjectMapper)
    }
}
