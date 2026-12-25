package io.micronaut.spring.web.annotation

import io.micronaut.http.HttpStatus
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification

@MicronautTest
class ExceptionHandlerSpec extends Specification {

    @Inject
    @Client("/exception-handler")
    HttpClient client

    void "a handler for #type answers #status with #body"() {
        expect:
        answer(type) == [status, body]

        where:
        type             | status                     | body
        'one'            | HttpStatus.OK              | 'one: one'
        'member'         | HttpStatus.OK              | 'member: member'
        'no-value'       | HttpStatus.OK              | 'noValue: no-value'
        'no-parameter'   | HttpStatus.OK              | 'noParameter'
        'several-first'  | HttpStatus.OK              | 'several: several-first'
        'several-second' | HttpStatus.OK              | 'several: several-second'
        'inherited'      | HttpStatus.OK              | 'inherited: inherited'
        'status'         | HttpStatus.CONFLICT        | 'status: status'
        'entity'         | HttpStatus.GATEWAY_TIMEOUT | 'entity: entity'
    }

    void "an exception that no handler names is not handled"() {
        when:
        def (status, body) = answer('other')

        then:
        status == HttpStatus.INTERNAL_SERVER_ERROR
        !body.contains('several')
    }

    private List answer(String type) {
        try {
            def response = client.toBlocking().exchange("/$type", String)
            [response.status(), response.body()]
        } catch (HttpClientResponseException e) {
            [e.status, e.response.getBody(String).orElse(null)]
        }
    }
}
