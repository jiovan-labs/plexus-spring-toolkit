/*
 * Copyright (c) 2026 Jiovan Ltd. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.jiovan.plexus.spring.toolkit.annotation;


import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import com.jiovan.plexus.spring.toolkit.registrar.JacksonValueEnumRegistrar;
import tools.jackson.databind.ObjectMapper;


/**
 * Annotation that enables value-based JSON serialization and deserialization for {@link com.jiovan.plexus.common.toolkit.enumeration.ValueEnum}
 * <p>
 * Unlike Jackson's default enum deserialization (which uses {@code Enum.toString()} in Jackson 3 and whose
 * {@code spring.jackson.mapper.accept-case-insensitive-enums} property only toggles case-insensitive comparison),
 * this annotation resolves enums by {@link com.jiovan.plexus.common.toolkit.enumeration.ValueEnum#getValue()}
 * and {@code Enum.name()}. Case sensitivity of that resolution is controlled by {@link #caseSensitive()},
 * which takes precedence over Spring Boot's {@code spring.jackson.mapper.accept-case-insensitive-enums} property.
 *
 * @author David Hsing
 *
 * @see com.jiovan.plexus.spring.toolkit.registrar.JacksonValueEnumRegistrar
 */
@Target(value = ElementType.TYPE)
@Retention(value = RetentionPolicy.RUNTIME)
@Documented
@Configuration(proxyBeanMethods = false)
@Import(value = JacksonValueEnumRegistrar.class)
@ConditionalOnClass(value = ObjectMapper.class)
@SuppressWarnings("unused")
public @interface EnableJacksonValueEnum {
    /**
     * Whether enum deserialization is case-sensitive for the autoconfigured JSON mapper.
     * When {@code false}, enables {@link tools.jackson.databind.MapperFeature#ACCEPT_CASE_INSENSITIVE_ENUMS}
     * (the same flag as {@code spring.jackson.mapper.accept-case-insensitive-enums}) for both
     * {@link com.jiovan.plexus.common.toolkit.enumeration.ValueEnum#getValue()} and {@code Enum.name()} matching.
     *
     * @return whether enum deserialization is case-sensitive
     */
    boolean caseSensitive() default true;

    /**
     * Returns the enum classes excluded from value-based JSON handling
     *
     * @return the excluded enum classes
     */
    Class<?>[] excludes() default {};
}
