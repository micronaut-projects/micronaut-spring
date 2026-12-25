/*
 * Copyright 2017-2020 original authors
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

import io.micronaut.core.annotation.AnnotationClassValue;
import io.micronaut.core.annotation.AnnotationMetadata;
import io.micronaut.core.annotation.AnnotationValue;
import io.micronaut.core.annotation.AnnotationValueBuilder;
import io.micronaut.core.util.ArrayUtils;
import io.micronaut.http.annotation.Error;
import io.micronaut.inject.visitor.VisitorContext;
import io.micronaut.spring.annotation.AbstractSpringAnnotationMapper;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;

/**
 * Maps Spring ExceptionHandler to Micronaut.
 *
 * @author graemerocher
 * @since 1.0
 */
public class ExceptionHandlerAnnotationMapper extends AbstractSpringAnnotationMapper {
    @Override
    protected List<AnnotationValue<?>> mapInternal(AnnotationValue<Annotation> annotation, VisitorContext visitorContext) {
        final AnnotationValueBuilder<Error> builder = AnnotationValue.builder(Error.class);
        AnnotationClassValue<?>[] exceptions = annotation.annotationClassValues(AnnotationMetadata.VALUE_MEMBER);
        if (ArrayUtils.isEmpty(exceptions)) {
            exceptions = annotation.annotationClassValues("exception");
        }
        // @Error takes one exception: micronaut-spring-web adds the routes of the others
        if (ArrayUtils.isNotEmpty(exceptions)) {
            builder.member(AnnotationMetadata.VALUE_MEMBER, exceptions[0]);
        }
        return Collections.singletonList(
                builder
                    .build()
        );
    }

    @Override
    public String getName() {
        return "org.springframework.web.bind.annotation.ExceptionHandler";
    }
}
