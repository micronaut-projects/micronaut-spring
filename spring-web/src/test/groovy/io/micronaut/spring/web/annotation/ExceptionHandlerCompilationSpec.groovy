package io.micronaut.spring.web.annotation

import io.micronaut.annotation.processing.test.AbstractTypeElementSpec

class ExceptionHandlerCompilationSpec extends AbstractTypeElementSpec {

    void "a handler that names no exception is not compiled"() {
        when:
        buildBeanDefinition('test.TestController', '''
package test;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TestController {

    @ExceptionHandler
    public String handle() {
        return "";
    }
}
''')

        then:
        RuntimeException e = thrown()
        e.message.contains('@ExceptionHandler needs an exception, as its value or as a parameter of the method')
    }
}
