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

package com.jiovan.plexus.spring.toolkit.jackson.deserializer;


import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import com.jiovan.plexus.common.toolkit.enumeration.ValueEnum;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.type.LogicalType;


/**
 * {@link ValueDeserializer} for deserializing {@link ValueEnum} by its value, falling back to its enum name
 * <p>
 * The enum value is matched first, then the enum name. When
 * {@link MapperFeature#ACCEPT_CASE_INSENSITIVE_ENUMS} is enabled, both matches ignore case.
 *
 * @author David Hsing
 *
 * @see tools.jackson.databind.ValueDeserializer
 */
@SuppressWarnings("unused")
public class ValueEnumDeserializer extends ValueDeserializer<Object> {
    private final Class<?> enumClass;
    private final Map<String, Object> lookupByValue;
    private final Map<String, Object> lookupByName;
    private final Map<String, Object> lookupByLowerCaseValue;
    private final Map<String, Object> lookupByLowerCaseName;

    public ValueEnumDeserializer(@Nonnull Class<?> enumClass) {
        this.enumClass = enumClass;
        this.lookupByValue = new LinkedHashMap<>();
        this.lookupByName = new LinkedHashMap<>();
        this.lookupByLowerCaseValue = new LinkedHashMap<>();
        this.lookupByLowerCaseName = new LinkedHashMap<>();
        Object[] constants = enumClass.getEnumConstants();
        if (constants == null) {
            return;
        }
        for (Object item : constants) {
            if (!(item instanceof Enum<?> constant)) {
                continue;
            }
            String name = constant.name();
            lookupByName.putIfAbsent(name, constant);
            lookupByLowerCaseName.putIfAbsent(name.toLowerCase(Locale.ROOT), constant);    // $NON-NLS-1$
            if (constant instanceof ValueEnum<?> valueEnum) {
                Object value = valueEnum.getValue();
                if (value != null) {
                    String key = String.valueOf(value);
                    lookupByValue.putIfAbsent(key, constant);
                    lookupByLowerCaseValue.putIfAbsent(key.toLowerCase(Locale.ROOT), constant);
                }
            }
        }
    }

    @Override
    @Nullable
    public Object deserialize(@Nullable JsonParser parser, @Nullable DeserializationContext context) {
        if (parser == null || context == null || parser.currentToken() == JsonToken.VALUE_NULL) {
            return null;
        }
        if (!parser.currentToken().isScalarValue()) {
            return context.handleUnexpectedToken(enumClass, parser);
        }
        String text = parser.getString();
        Object result = lookupExact(text);
        String trimmed = (text == null) ? null : text.trim();
        if (result == null && trimmed != null && !trimmed.equals(text)) {
            result = lookupExact(trimmed);
        }
        if (result == null && trimmed != null && context.isEnabled(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)) {
            result = lookupIgnoreCase(trimmed);
        }
        if (result == null) {
            Set<String> accepted = new LinkedHashSet<>(lookupByValue.keySet());
            accepted.addAll(lookupByName.keySet());
            return context.handleWeirdStringValue(enumClass, String.valueOf(text), "not one of the values accepted for Enum class: %s", accepted);    // $NON-NLS-1$
        }
        return result;
    }

    @Override
    public boolean isCachable() {
        return true;
    }

    @Override
    @Nonnull
    public LogicalType logicalType() {
        return LogicalType.Enum;
    }

    @Nullable
    private Object lookupExact(@Nullable String text) {
        if (text == null) {
            return null;
        }
        Object result = lookupByValue.get(text);
        return (result != null) ? result : lookupByName.get(text);
    }

    @Nullable
    private Object lookupIgnoreCase(@Nonnull String text) {
        String lowerCase = text.toLowerCase(Locale.ROOT);
        Object result = lookupByLowerCaseValue.get(lowerCase);
        return (result != null) ? result : lookupByLowerCaseName.get(lowerCase);
    }
}
