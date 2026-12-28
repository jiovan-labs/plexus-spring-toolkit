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

package com.jiovan.plexus.spring.toolkit.registrar;


import java.lang.annotation.Annotation;
import java.util.Arrays;
import jakarta.annotation.Nonnull;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ImportAware;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.annotation.Order;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.Assert;
import com.jiovan.plexus.common.toolkit.constant.AssertMessageConst;
import com.jiovan.plexus.spring.toolkit.annotation.EnableJacksonValueEnum;
import com.jiovan.plexus.spring.toolkit.jackson.module.ValueEnumModule;
import tools.jackson.databind.MapperFeature;


/**
 * Registrar of value-based JSON handling for {@link com.jiovan.plexus.common.toolkit.enumeration.ValueEnum}
 *
 * @author David Hsing
 *
 * @see org.springframework.context.annotation.ImportAware
 * @see org.springframework.context.annotation.ImportBeanDefinitionRegistrar
 */
public class JacksonValueEnumRegistrar implements ImportAware {
    /**
     * The annotation type that enables this registrar.
     */
    private final Class<? extends Annotation> annotation = EnableJacksonValueEnum.class;

    /**
     * The resolved attributes of the enabling annotation.
     */
    private AnnotationAttributes attributes;

    /**
     * Read the enabling annotation attributes from the importing class metadata.
     *
     * @param metadata The annotation metadata of the importing class
     *
     * @throws IllegalArgumentException If the enabling annotation is not present on the importing class
     */
    @Override
    public void setImportMetadata(@Nonnull AnnotationMetadata metadata) {
        attributes = AnnotationAttributes.fromMap(metadata.getAnnotationAttributes(annotation.getName()));
        if (attributes == null) {
            throw new IllegalArgumentException(String.format("@%s is not present on importing class: %s", annotation.getSimpleName(), metadata.getClassName()));    // $NON-NLS-1$
        }
    }

    /**
     * {@link tools.jackson.databind.json.JsonMapper#builder()} for {@link com.jiovan.plexus.common.toolkit.enumeration.ValueEnum}
     * <p>
     * These customizer beans can be ordered (Spring own customizer has an order of 0)
     */
    @Bean
    @Order(value = 130)
    public JsonMapperBuilderCustomizer jacksonValueEnumMapperCustomizer() {
        Assert.notNull(attributes, AssertMessageConst.NOT_NULL);
        boolean caseSensitive = BooleanUtils.isTrue(attributes.getBoolean("caseSensitive"));    // $NON-NLS-1$
        Class<?>[] excludes = attributes.getClassArray("excludes");    // $NON-NLS-1$
        return builder -> {
            builder.addModules(new ValueEnumModule(Arrays.asList(excludes)));
            builder.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, !caseSensitive);
        };
    }
}
