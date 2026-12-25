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
package io.micronaut.spring.web.annotation;

import io.micronaut.core.annotation.Internal;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Status;
import io.micronaut.inject.ast.MethodElement;
import io.micronaut.inject.visitor.TypeElementQuery;
import io.micronaut.inject.visitor.TypeElementVisitor;
import io.micronaut.inject.visitor.VisitorContext;

import java.util.Arrays;
import java.util.Set;

/**
 * Lets a Spring {@code @ExceptionHandler} method without a {@code @ResponseStatus} answer with status 200,
 * as in Spring. An error route of Micronaut would answer with status 500. A method that doesn't say which
 * exception it handles is an error, also as in Spring, because it would handle every one.
 *
 * @since 6.2.0
 */
@Internal
public final class ExceptionHandlerStatusVisitor implements TypeElementVisitor<Object, Object> {

    private static final String EXCEPTION_HANDLER = "org.springframework.web.bind.annotation.ExceptionHandler";
    private static final String ROUTE_BUILDER = "io.micronaut.spring.web.ExceptionHandlerRouteBuilder";

    @Override
    public VisitorKind getVisitorKind() {
        return VisitorKind.ISOLATING;
    }

    @Override
    public Set<String> getSupportedAnnotationNames() {
        return Set.of(EXCEPTION_HANDLER);
    }

    @Override
    public String getElementType() {
        return EXCEPTION_HANDLER;
    }

    @Override
    public TypeElementQuery query() {
        return TypeElementQuery.onlyMethods();
    }

    @Override
    public void visitMethod(MethodElement element, VisitorContext context) {
        int exceptions = Math.max(element.stringValues(EXCEPTION_HANDLER).length, element.stringValues(EXCEPTION_HANDLER, "exception").length);
        if (exceptions > 1 && context.getClassElement(ROUTE_BUILDER).isEmpty()) {
            context.warn("@ExceptionHandler handles only the first of its exceptions if the application runs without micronaut-spring-web", element);
        }
        if (exceptions == 0 && Arrays.stream(element.getParameters()).noneMatch(parameter -> parameter.getType().isAssignable(Throwable.class))) {
            context.fail("@ExceptionHandler needs an exception, as its value or as a parameter of the method", element);
        } else if (!element.hasAnnotation(Status.class)) {
            element.annotate(Status.class, builder -> builder.value(HttpStatus.OK));
        }
    }
}
