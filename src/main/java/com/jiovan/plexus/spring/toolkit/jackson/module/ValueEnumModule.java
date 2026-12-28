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

package com.jiovan.plexus.spring.toolkit.jackson.module;


import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jiovan.plexus.common.toolkit.enumeration.ValueEnum;
import com.jiovan.plexus.spring.toolkit.jackson.deserializer.ValueEnumDeserializer;
import com.jiovan.plexus.spring.toolkit.jackson.serializer.ValueEnumSerializer;
import tools.jackson.core.Version;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.deser.Deserializers;
import tools.jackson.databind.ser.Serializers;


/**
 * Jackson module that serializes and deserializes {@link ValueEnum} types by their value
 *
 * @author David Hsing
 *
 * @see tools.jackson.databind.JacksonModule
 * @see com.jiovan.plexus.spring.toolkit.annotation.EnableJacksonValueEnum
 */
public class ValueEnumModule extends JacksonModule {
    private static final String MODULE_NAME = "ValueEnumModule";    // $NON-NLS-1$

    private final Set<Class<?>> excludes;

    /**
     * Create a module without excluded enum classes.
     */
    public ValueEnumModule() {
        this(Collections.emptyList());
    }

    /**
     * Create a module with excluded enum classes.
     *
     * @param excludes The enum classes excluded from value-based JSON handling, may be {@code null}
     */
    public ValueEnumModule(@Nullable Collection<Class<?>> excludes) {
        this.excludes = (excludes == null || excludes.isEmpty()) ? Collections.emptySet() : new HashSet<>(excludes);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public String getModuleName() {
        return MODULE_NAME;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nonnull
    public Version version() {
        return Version.unknownVersion();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setupModule(@Nonnull SetupContext context) {
        context.addSerializers(new ValueEnumSerializers(excludes));
        context.addDeserializers(new ValueEnumDeserializers(excludes));
    }

    private static boolean isSupported(@Nullable Class<?> rawClass, @Nonnull Set<Class<?>> excludes) {
        return rawClass != null && rawClass.isEnum() && ValueEnum.class.isAssignableFrom(rawClass) && !excludes.contains(rawClass);
    }

    private static class ValueEnumSerializers extends Serializers.Base {
        private final Set<Class<?>> excludes;

        private ValueEnumSerializers(@Nonnull Set<Class<?>> excludes) {
            this.excludes = excludes;
        }

        @Override
        @Nullable
        public ValueSerializer<?> findEnumSerializer(@Nullable SerializationConfig config, @Nullable JavaType type, @Nullable BeanDescription.Supplier beanDescRef, @Nullable JsonFormat.Value formatOverrides) {
            if (type == null || !isSupported(type.getRawClass(), excludes)) {
                return null;
            }
            return new ValueEnumSerializer();
        }
    }

    private static class ValueEnumDeserializers extends Deserializers.Base {
        private final Set<Class<?>> excludes;

        private ValueEnumDeserializers(@Nonnull Set<Class<?>> excludes) {
            this.excludes = excludes;
        }

        @Override
        @Nullable
        public ValueDeserializer<?> findEnumDeserializer(@Nullable JavaType type, @Nullable DeserializationConfig config, @Nullable BeanDescription.Supplier beanDescRef) {
            if (type == null || !isSupported(type.getRawClass(), excludes)) {
                return null;
            }
            return new ValueEnumDeserializer(type.getRawClass());
        }

        @Override
        public boolean hasDeserializerFor(@Nullable DeserializationConfig config, @Nullable Class<?> valueType) {
            return isSupported(valueType, excludes);
        }
    }
}
