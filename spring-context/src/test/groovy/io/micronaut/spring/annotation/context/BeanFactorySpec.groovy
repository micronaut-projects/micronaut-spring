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

import io.micronaut.inject.qualifiers.Qualifiers
import io.micronaut.context.RuntimeBeanDefinition
import io.micronaut.context.annotation.Factory
import io.micronaut.context.env.Environment
import io.micronaut.spring.context.MicronautApplicationContext
import jakarta.inject.Named
import jakarta.inject.Singleton
import org.springframework.beans.factory.BeanCreationException
import org.springframework.beans.factory.BeanIsNotAFactoryException
import org.springframework.beans.factory.BeanNotOfRequiredTypeException
import org.springframework.beans.factory.FactoryBean
import org.springframework.beans.factory.NoSuchBeanDefinitionException
import org.springframework.beans.factory.config.ConfigurableBeanFactory
import org.springframework.context.support.GenericApplicationContext
import org.springframework.core.ParameterizedTypeReference
import spock.lang.Specification

import java.util.concurrent.Callable
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier

class BeanFactorySpec extends Specification {

    void "test register named singleton"() {

        given:
        def context = new MicronautApplicationContext()

        when:
        context.start()
        ConfigurableBeanFactory beanFactory = context.beanFactory

        then:
        beanFactory.beanDefinitionNames.length > 0

        when:
        beanFactory.registerSingleton("foo", new Foo())

        then:
        beanFactory.containsSingleton("foo")
        beanFactory.containsBean("foo")
        beanFactory.isSingleton("foo")
        beanFactory.getBean("foo") instanceof Foo
        beanFactory.getBeanNamesForType(Foo) == ['foo'] as String[]
        beanFactory.getBeansOfType(Foo).size() == 1
        beanFactory.getType("foo") == Foo
        beanFactory.getBean(Environment)
        beanFactory.getSingletonCount() == 1
        beanFactory.getSingletonNames() == ['foo'] as String[]
        beanFactory.getSingleton("foo") instanceof Foo

        when:
        beanFactory.registerAlias("foo", "foo2")

        then:
        beanFactory.getAliases("foo").size() == 1
        beanFactory.getBean("foo2")

        cleanup:
        context.close()

    }

    void "test get a FactoryBean and its product by name and parameterized type"() {
        given:
        def context = new MicronautApplicationContext()
        context.start()
        context.beanFactory.registerSingleton("text", new StringFactoryBean())
        context.beanFactory.registerSingleton("textSupplier", new SupplierFactoryBean())
        context.beanFactory.registerAlias("text", "textAlias")

        expect:
        context.getBean("text", new ParameterizedTypeReference<String>() {}) == "product"
        context.getBean("textAlias", new ParameterizedTypeReference<String>() {}) == "product"
        context.getBean("textSupplier", new ParameterizedTypeReference<Supplier<String>>() {}).get() == "supplied"
        context.getBean("&text", new ParameterizedTypeReference<FactoryBean<String>>() {}) instanceof StringFactoryBean

        when:
        context.getBean("textSupplier", new ParameterizedTypeReference<Supplier<Integer>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when:
        context.getBean("&text", new ParameterizedTypeReference<FactoryBean<Integer>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        cleanup:
        context.close()
    }

    void "test get a bean of the parent by name and parameterized type"() {
        given:
        def parent = new GenericApplicationContext()
        parent.beanFactory.registerSingleton("inParent", new IntegerSupplier())
        parent.beanFactory.registerSingleton("lengths", new IntegerSupplier())
        parent.beanFactory.registerSingleton("runtime", new IntegerSupplier())
        parent.refresh()
        def context = new MicronautApplicationContext()
        context.start()
        context.setParent(parent)
        context.beanFactory.beanContext.registerBeanDefinition(
            RuntimeBeanDefinition.builder(Function, { Function.identity() } as Supplier<Function>)
                .qualifier(Qualifiers.byName("runtime"))
                .build()
        )

        expect:
        context.getBean("inParent", new ParameterizedTypeReference<Supplier<Integer>>() {}).get() == 1

        when:
        context.getBean("inParent", new ParameterizedTypeReference<Supplier<String>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when: 'the context has a bean of another type with the name'
        context.getBean("lengths", new ParameterizedTypeReference<Supplier<Integer>>() {})

        then: 'it hides the one of the parent'
        thrown(BeanNotOfRequiredTypeException)

        when: 'the bean of another type was registered at runtime'
        context.getBean("runtime", new ParameterizedTypeReference<Supplier<Integer>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when:
        context.getBean("missing", new ParameterizedTypeReference<Supplier<Integer>>() {})

        then:
        thrown(NoSuchBeanDefinitionException)

        cleanup:
        context.close()
        parent.close()
    }

    void "test get a bean by name and parameterized type"() {
        given:
        def context = new MicronautApplicationContext()
        context.start()
        ConfigurableBeanFactory beanFactory = context.beanFactory
        def registered = new Foo()
        beanFactory.registerSingleton("foo", registered)
        beanFactory.registerAlias("foo", "foo2")
        beanFactory.registerAlias("lengths", "lengthsAlias")
        String name = context.getBeanNamesForType(StringSupplier)[0]
        String produced = context.getBeanNamesForType(Function).find { context.getBean(it).is(context.getBean(LengthFunctionHolder).function) }

        expect: 'a bean defined by Micronaut is found from the context and from the factory'
        context.getBean(name, new ParameterizedTypeReference<Supplier<String>>() {}).get() == "supplied"
        beanFactory.getBean(name, new ParameterizedTypeReference<Supplier<String>>() {}).get() == "supplied"

        and: 'the type arguments a factory method declares are known, though the instance does not have them'
        context.getBean(produced, new ParameterizedTypeReference<Function<String, List<Integer>>>() {}).apply("ab") == [2]

        and: 'the bean is also found by its Micronaut qualifier, as it is by class'
        context.getBean("lengths", Function).apply("ab") == [2]
        context.getBean("lengths", new ParameterizedTypeReference<Function<String, List<Integer>>>() {}).apply("ab") == [2]

        and: 'an alias of the qualifier works too'
        context.getBean("lengthsAlias", new ParameterizedTypeReference<Function<String, List<Integer>>>() {}).apply("ab") == [2]

        and: 'the type arguments select between beans with the same qualifier'
        context.getBean("value", new ParameterizedTypeReference<Callable<String>>() {}).call() == "one"
        context.getBean("value", new ParameterizedTypeReference<Callable<Integer>>() {}).call() == 1

        and: 'so is a singleton registered with Spring, also by its alias'
        context.getBean("foo", new ParameterizedTypeReference<Foo>() {}).is(registered)
        context.getBean("foo2", new ParameterizedTypeReference<Foo>() {}).is(registered)

        when:
        context.getBean(name, new ParameterizedTypeReference<List<String>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when: 'only the type argument differs'
        def integerSupplier = new ParameterizedTypeReference<Supplier<Integer>>() {}
        context.getBean(name, integerSupplier)

        then: 'the exception has the whole requested type'
        def e = thrown(BeanNotOfRequiredTypeException)
        e.genericRequiredType == integerSupplier.type

        when: 'only a nested type argument differs'
        context.getBean(produced, new ParameterizedTypeReference<Function<String, List<String>>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when: 'a singleton registered with Spring has the name of a bean defined by Micronaut'
        beanFactory.registerSingleton(name, new IntegerSupplier())

        then: 'the type arguments are the ones of the singleton'
        context.getBean(name, integerSupplier).get() == 1

        when:
        context.getBean(name, new ParameterizedTypeReference<Supplier<String>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when: 'the bean declares a wildcard, it matches a wildcard with the same bound'
        context.getBean("numbers", new ParameterizedTypeReference<Consumer<? extends Number>>() {})

        then:
        noExceptionThrown()

        when: 'but not a type that accepts every number'
        context.getBean("numbers", new ParameterizedTypeReference<Consumer<Number>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when: 'Micronaut fails to create the qualified bean'
        context.getBean("broken", new ParameterizedTypeReference<Callable<String>>() {})

        then:
        thrown(BeanCreationException)

        when: 'Micronaut fails to create the bean found by its generated name'
        context.getBean(beanFactory.getBeanNamesForType(BrokenBean)[0], new ParameterizedTypeReference<BrokenBean>() {})

        then:
        thrown(BeanCreationException)

        when: 'the bean declares a generic array'
        def arrays = context.getBean("arrays", new ParameterizedTypeReference<Supplier<List<String>[]>>() {})

        then:
        arrays.get().length == 0

        when: 'the component type of the array differs'
        context.getBean("arrays", new ParameterizedTypeReference<Supplier<List<Integer>[]>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when: 'a bean that is not a FactoryBean is requested as one'
        context.getBean("&lengths", new ParameterizedTypeReference<Function<String, List<Integer>>>() {})

        then:
        thrown(BeanIsNotAFactoryException)

        when: 'a type argument of the qualified bean differs'
        context.getBean("lengths", new ParameterizedTypeReference<Function<Integer, List<Integer>>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when: 'only a nested type argument of the qualified bean differs'
        context.getBean("lengths", new ParameterizedTypeReference<Function<String, List<String>>>() {})

        then:
        thrown(BeanNotOfRequiredTypeException)

        when:
        context.getBean("missing", new ParameterizedTypeReference<List<String>>() {})

        then:
        thrown(NoSuchBeanDefinitionException)

        cleanup:
        context.close()
    }

    static class Foo {}

    static class StringFactoryBean implements FactoryBean<String> {
        @Override
        String getObject() {
            return "product"
        }

        @Override
        Class<?> getObjectType() {
            return String
        }
    }

    static class SupplierFactoryBean implements FactoryBean<Supplier<String>> {
        @Override
        Supplier<String> getObject() {
            return { "supplied" } as Supplier<String>
        }

        @Override
        Class<?> getObjectType() {
            return Supplier
        }
    }

    static class BrokenBean {}

    static class IntegerSupplier implements Supplier<Integer> {
        @Override
        Integer get() {
            return 1
        }
    }

    @Factory
    static class GenericBeanFactory {
        @Singleton
        @Named("lengths")
        Function<String, List<Integer>> lengths() {
            return { String s -> [s.length()] } as Function<String, List<Integer>>
        }

        @Singleton
        @Named("value")
        Callable<String> stringValue() {
            return { "one" } as Callable<String>
        }

        @Singleton
        @Named("numbers")
        Consumer<? extends Number> numbers() {
            return { Integer i -> } as Consumer<Integer>
        }

        @Singleton
        @Named("arrays")
        Supplier<List<String>[]> arrays() {
            return { new List[0] } as Supplier<List<String>[]>
        }

        @Singleton
        BrokenBean brokenBean() {
            throw new IllegalStateException("broken")
        }

        @Singleton
        @Named("broken")
        Callable<String> broken() {
            throw new IllegalStateException("broken")
        }

        @Singleton
        @Named("value")
        Callable<Integer> integerValue() {
            return { 1 } as Callable<Integer>
        }
    }

    @Singleton
    static class LengthFunctionHolder {
        final Function<String, List<Integer>> function

        LengthFunctionHolder(@Named("lengths") Function<String, List<Integer>> function) {
            this.function = function
        }
    }

    @Singleton
    static class StringSupplier implements Supplier<String> {
        @Override
        String get() {
            return "supplied"
        }
    }
}
