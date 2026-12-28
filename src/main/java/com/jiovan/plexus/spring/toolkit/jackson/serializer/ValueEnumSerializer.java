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

package com.jiovan.plexus.spring.toolkit.jackson.serializer;


import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import com.jiovan.plexus.common.toolkit.enumeration.ValueEnum;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;


/**
 * {@link tools.jackson.databind.ValueSerializer} for serializing {@link ValueEnum} as its value
 * <p>
 * If the value is {@code null}, the enum name is written instead.
 *
 * @author David Hsing
 *
 * @see tools.jackson.databind.ValueSerializer
 */
@SuppressWarnings("unused")
public class ValueEnumSerializer extends ValueSerializer<ValueEnum<?>> {
    /**
     * Serialize a {@link ValueEnum} by writing its value.
     *
     * @param value The enum value to serialize, may be {@code null}
     * @param generator The JSON generator used for output
     * @param context The serialization context, may be {@code null}
     */
    @Override
    public void serialize(@Nullable ValueEnum<?> value, @Nonnull JsonGenerator generator, @Nullable SerializationContext context) {
        if (value == null) {
            generator.writeNull();
            return;
        }
        Object item = value.getValue();
        if (item == null) {
            item = ((Enum<?>) value).name();
        }
        if (context == null) {
            generator.writeString(String.valueOf(item));
            return;
        }
        context.writeValue(generator, item);
    }
}
