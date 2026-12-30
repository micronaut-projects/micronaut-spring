/*
 * Copyright 2017-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.spring.web;

import io.micronaut.context.BeanContext;
import io.micronaut.context.ExecutionHandleLocator;
import io.micronaut.context.processor.BeanDefinitionProcessor;
import io.micronaut.core.annotation.Internal;
import io.micronaut.core.convert.ConversionService;
import io.micronaut.core.util.ArrayUtils;
import io.micronaut.http.annotation.Controller;
import io.micronaut.inject.BeanDefinition;
import io.micronaut.inject.ExecutableMethod;
import io.micronaut.web.router.DefaultRouteBuilder;
import jakarta.inject.Singleton;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Adds the error routes of an {@link ExceptionHandler} that names several exceptions. Micronaut's
 * {@link io.micronaut.http.annotation.Error} takes one exception, so the annotation mapping covers
 * the first, and this class the others.
 *
 * @since 6.2.0
 */
@Internal
@Singleton
final class ExceptionHandlerRouteBuilder extends DefaultRouteBuilder implements BeanDefinitionProcessor<Controller> {

    ExceptionHandlerRouteBuilder(ExecutionHandleLocator executionHandleLocator,
                                 UriNamingStrategy uriNamingStrategy,
                                 ConversionService conversionService) {
        super(executionHandleLocator, uriNamingStrategy, conversionService);
    }

    @Override
    public void process(BeanDefinition<?> beanDefinition, BeanContext beanContext) {
        for (ExecutableMethod<?, ?> method : beanDefinition.getExecutableMethods()) {
            if (method.hasAnnotation(ExceptionHandler.class)) {
                addRoutes(beanDefinition.getBeanType(), method);
            }
        }
    }

    private void addRoutes(Class<?> controller, ExecutableMethod<?, ?> method) {
        Class<?>[] exceptions = method.classValues(ExceptionHandler.class);
        if (ArrayUtils.isEmpty(exceptions)) {
            exceptions = method.classValues(ExceptionHandler.class, "exception");
        }
        for (int i = 1; i < exceptions.length; i++) {
            error(controller, exceptions[i].asSubclass(Throwable.class), controller, method.getMethodName(), method.getArgumentTypes());
        }
    }
}
