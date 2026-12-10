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

package com.jiovan.plexus.spring.toolkit.util;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.jiovan.plexus.common.toolkit.constant.RegexVariantConst;
import com.jiovan.plexus.common.toolkit.util.BeanUtilsWraps;
import com.jiovan.plexus.common.toolkit.util.ConstructorUtilsWraps;
import com.jiovan.plexus.common.toolkit.util.MapPlainWraps;


/**
 * Utilities for collecting multilingual values submitted by the LocaleInput component
 *
 * @author David Hsing
 * @see "https://jiovan-labs.github.io/ant-buddy-pro/form/locale-input"
 */
@SuppressWarnings({"unused", "UnusedReturnValue"})
public abstract class LocaleInputWraps {
    private static final Pattern LOCALE_KEY_PATTERN = Pattern.compile("^(.+)\\[(" + RegexVariantConst.LANGUAGE_TAG + ")]$");

    /**
     * Collect multilingual values from the given request
     * <p>
     * Only parameters in the form of {@code field[lang-tag]} are collected. Both regular
     * parameters and payloads are inspected, with blank values kept as-is and single-element
     * arrays not unwrapped.
     *
     * @param request The HTTP request, may be {@code null}
     *
     * @return A table keyed by field name and language tag, never {@code null}
     */
    @Nullable
    public static Table<String, String, String> collectLocalesToTable(@Nullable HttpServletRequest request) {
        return collectLocalesToTable(request, false);
    }

    /**
     * Collect multilingual values from the given request
     *
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank parameter values as {@code null}
     *
     * @return A table keyed by field name and language tag, never {@code null}
     */
    @Nullable
    public static Table<String, String, String> collectLocalesToTable(@Nullable HttpServletRequest request, boolean emptyAsNull) {
        return collectLocalesToTable(request, emptyAsNull, false);
    }

    /**
     * Collect multilingual values from the given request
     *
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank parameter values as {@code null}
     * @param includePayload Whether to include JSON or XML payload parameters
     *
     * @return A table keyed by field name and language tag, never {@code null}
     */
    @Nullable
    public static Table<String, String, String> collectLocalesToTable(@Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload) {
        return collectLocalesToTable(request, emptyAsNull, includePayload, false);
    }

    /**
     * Collect multilingual values from the given request
     *
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank parameter values as {@code null}
     * @param includePayload Whether to include JSON or XML payload parameters
     * @param unwrapSingleArray Whether to unwrap single-element arrays to plain values
     *
     * @return A table keyed by field name and language tag, never {@code null}
     */
    @Nullable
    public static Table<String, String, String> collectLocalesToTable(@Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray) {
        if (request == null) {
            return null;
        }
        Map<String, Object> params = RequestParamWraps.getParameterObjectMap(request, emptyAsNull, includePayload, unwrapSingleArray);
        return collectLocalesToTable(params);
    }

    /**
     * Collect multilingual values from the given parameter map
     * <p>
     * Only entries in the form of {@code field[lang-tag]} are collected. Default values without
     * a language tag, non-language bracketed keys such as {@code field[0]} and entries whose
     * value is not a non-blank string are ignored.
     *
     * @param parameters The parameter map, may be {@code null}
     *
     * @return A table keyed by field name and language tag, never {@code null}
     */
    @Nullable
    public static Table<String, String, String> collectLocalesToTable(@Nullable Map<String, Object> parameters) {
        if (MapPlainWraps.isEmpty(parameters)) {
            return null;
        }
        Table<String, String, String> result = HashBasedTable.create();
        parameters.forEach((k, v) -> {
            if (StringUtils.isBlank(k) || !(v instanceof String value) || StringUtils.isBlank(value)) {
                return;
            }
            Matcher matcher = LOCALE_KEY_PATTERN.matcher(k);
            if (!matcher.matches()) {
                return;
            }
            String field = StringUtils.trimToNull(matcher.group(1));
            if (field != null) {
                result.put(field, matcher.group(2), value);
            }
        });
        return result.isEmpty() ? null : result;
    }

    /**
     * Transfer collected multilingual values to a list of beans, one bean per language tag
     * <p>
     * The language tag is not written into the bean automatically. Each row of the table is
     * treated as a bean property name, and only writable properties are populated.
     *
     * @param clazz The bean class, must declare a no-argument constructor
     * @param table The collected multilingual values, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when the input is invalid or construction fails
     */
    @Nullable
    public static <T> List<T> transferTableToBeans(@Nullable Class<T> clazz, @Nullable Table<String, String, String> table) {
        return transferTableToBeans(clazz, table, null);
    }

    /**
     * Transfer collected multilingual values to a list of beans, one bean per language tag
     * <p>
     * The language tag is not written into the bean automatically. Each row of the table is
     * treated as a bean property name, and only writable properties are populated. When an
     * action is provided, it is applied after all properties are set and before the bean is
     * added to the result.
     *
     * @param clazz The bean class, must declare a no-argument constructor
     * @param table The collected multilingual values, may be {@code null}
     * @param action An optional action receiving the bean and its language tag, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when the input is invalid, construction
     * fails, or the action throws an exception
     */
    @Nullable
    public static <T> List<T> transferTableToBeans(@Nullable Class<T> clazz, @Nullable Table<String, String, String> table, @Nullable BiConsumer<T, String> action) {
        if (clazz == null || table == null || table.isEmpty()) {
            return null;
        }
        return transferTableToBeans(() -> ConstructorUtilsWraps.invokeConstructor(clazz), table, action);
    }

    /**
     * Transfer collected multilingual values to a list of beans, one bean per language tag
     * <p>
     * The language tag is not written into the bean automatically. Each row of the table is
     * treated as a bean property name, and only writable properties are populated.
     *
     * @param supplier The bean factory, may be {@code null}
     * @param table The collected multilingual values, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when the input is invalid or construction fails
     */
    @Nullable
    public static <T> List<T> transferTableToBeans(@Nullable Supplier<T> supplier, @Nullable Table<String, String, String> table) {
        return transferTableToBeans(supplier, table, null);
    }

    /**
     * Transfer collected multilingual values to a list of beans, one bean per language tag
     * <p>
     * The language tag is not written into the bean automatically. Each row of the table is
     * treated as a bean property name, and only writable properties are populated. When an
     * action is provided, it is applied after all properties are set and before the bean is
     * added to the result.
     *
     * @param supplier The bean factory, may be {@code null}
     * @param table The collected multilingual values, may be {@code null}
     * @param action An optional action receiving the bean and its language tag, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when the input is invalid, construction
     * fails, or the action throws an exception
     */
    @Nullable
    public static <T> List<T> transferTableToBeans(@Nullable Supplier<T> supplier, @Nullable Table<String, String, String> table, @Nullable BiConsumer<T, String> action) {
        if (supplier == null || table == null || table.isEmpty()) {
            return null;
        }
        List<T> result = new ArrayList<>(table.columnKeySet().size());
        for (String langTag : table.columnKeySet()) {
            T bean;
            try {
                bean = supplier.get();
            } catch (Exception ignored) {
                return null;
            }
            if (bean == null) {
                return null;
            }
            table.column(langTag).forEach((field, value) -> BeanUtilsWraps.setPropertyQuietly(bean, field, value));
            if (action != null) {
                try {
                    action.accept(bean, langTag);
                } catch (Exception ignored) {
                    return null;
                }
            }
            result.add(bean);
        }
        return result;
    }

    /**
     * Extract multilingual inputs from the given parameter map to beans, one bean per language tag
     * <p>
     * Equivalent to calling {@link #extractLocalesToBeans(Supplier, Map, BiConsumer)} with a
     * {@code null} action. The language tag is not written into the bean automatically.
     *
     * @param supplier The bean factory, may be {@code null}
     * @param parameters The parameter map, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the factory
     *         is invalid, or construction fails
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Supplier<T> supplier, @Nullable Map<String, Object> parameters) {
        return extractLocalesToBeans(supplier, parameters, null);
    }

    /**
     * Extract multilingual inputs from the given parameter map to beans, one bean per language tag
     * <p>
     * Equivalent to calling {@link #extractLocalesToBeans(Class, Map, BiConsumer)} with a
     * {@code null} action. The language tag is not written into the bean automatically.
     *
     * @param clazz The bean class, must declare a no-argument constructor
     * @param parameters The parameter map, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the class
     *         is invalid, or construction fails
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Class<T> clazz, @Nullable Map<String, Object> parameters) {
        return extractLocalesToBeans(clazz, parameters, null);
    }

    /**
     * Extract multilingual inputs from the given request to beans with default parameter control
     * <p>
     * Uses {@code emptyAsNull = true}, {@code includePayload = false}, and
     * {@code unwrapSingleArray = false}. Equivalent to calling
     * {@link #extractLocalesToBeans(Supplier, HttpServletRequest, boolean, boolean, boolean, BiConsumer)}
     * with a {@code null} action.
     *
     * @param supplier The bean factory, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the factory
     *         is invalid, or construction fails
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Supplier<T> supplier, @Nullable HttpServletRequest request) {
        return extractLocalesToBeans(supplier, request, true, false, false, null);
    }

    /**
     * Extract multilingual inputs from the given request to beans with default parameter control
     * <p>
     * Uses {@code emptyAsNull = true}, {@code includePayload = false}, and
     * {@code unwrapSingleArray = false}. Equivalent to calling
     * {@link #extractLocalesToBeans(Class, HttpServletRequest, boolean, boolean, boolean, BiConsumer)}
     * with a {@code null} action.
     *
     * @param clazz The bean class, must declare a no-argument constructor
     * @param request The HTTP request, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the class
     *         is invalid, or construction fails
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Class<T> clazz, @Nullable HttpServletRequest request) {
        return extractLocalesToBeans(clazz, request, true, false, false, null);
    }

    /**
     * Extract multilingual inputs from the given parameter map to beans, one bean per language tag
     * <p>
     * Convenience entry combining {@link #collectLocalesToTable(Map)} and
     * {@link #transferTableToBeans(Supplier, Table, BiConsumer)}. The language tag is not written
     * into the bean automatically unless the action does so.
     *
     * @param supplier The bean factory, may be {@code null}
     * @param parameters The parameter map, may be {@code null}
     * @param action An optional action receiving the bean and its language tag, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the factory
     *         is invalid, construction fails, or the action throws an exception
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Supplier<T> supplier, @Nullable Map<String, Object> parameters, @Nullable BiConsumer<T, String> action) {
        return transferTableToBeans(supplier, collectLocalesToTable(parameters), action);
    }

    /**
     * Extract multilingual inputs from the given parameter map to beans, one bean per language tag
     * <p>
     * Beans are created through the given class's no-argument constructor, then populated from the
     * collected inputs. The action is applied after all properties are set and before the bean is
     * added to the result.
     *
     * @param clazz The bean class, must declare a no-argument constructor
     * @param parameters The parameter map, may be {@code null}
     * @param action An optional action receiving the bean and its language tag, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the class
     *         is invalid, construction fails, or the action throws an exception
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Class<T> clazz, @Nullable Map<String, Object> parameters, @Nullable BiConsumer<T, String> action) {
        if (clazz == null) {
            return null;
        }
        return extractLocalesToBeans(() -> ConstructorUtilsWraps.invokeConstructor(clazz), parameters, action);
    }

    /**
     * Extract multilingual inputs from the given request to beans with full parameter control
     * <p>
     * Equivalent to calling
     * {@link #extractLocalesToBeans(Supplier, HttpServletRequest, boolean, boolean, boolean, BiConsumer)}
     * with a {@code null} action.
     *
     * @param supplier The bean factory, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank parameter values as {@code null}
     * @param includePayload Whether to include JSON or XML payload parameters
     * @param unwrapSingleArray Whether to unwrap single-element arrays to plain values
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the factory
     *         is invalid, or construction fails
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Supplier<T> supplier, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray) {
        return extractLocalesToBeans(supplier, request, emptyAsNull, includePayload, unwrapSingleArray, null);
    }

    /**
     * Extract multilingual inputs from the given request to beans with full parameter control
     * <p>
     * Equivalent to calling
     * {@link #extractLocalesToBeans(Class, HttpServletRequest, boolean, boolean, boolean, BiConsumer)}
     * with a {@code null} action.
     *
     * @param clazz The bean class, must declare a no-argument constructor
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank parameter values as {@code null}
     * @param includePayload Whether to include JSON or XML payload parameters
     * @param unwrapSingleArray Whether to unwrap single-element arrays to plain values
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the class
     *         is invalid, or construction fails
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Class<T> clazz, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray) {
        return extractLocalesToBeans(clazz, request, emptyAsNull, includePayload, unwrapSingleArray, null);
    }

    /**
     * Extract multilingual inputs from the given request to beans with full parameter control
     * <p>
     * The request is first converted to a parameter map with the given options, then passed to
     * {@link #extractLocalesToBeans(Supplier, Map, BiConsumer)}. The action is applied after all
     * properties are set and before the bean is added to the result.
     *
     * @param supplier The bean factory, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank parameter values as {@code null}
     * @param includePayload Whether to include JSON or XML payload parameters
     * @param unwrapSingleArray Whether to unwrap single-element arrays to plain values
     * @param action An optional action receiving the bean and its language tag, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the factory
     *         is invalid, construction fails, or the action throws an exception
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Supplier<T> supplier, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable BiConsumer<T, String> action) {
        if (request == null) {
            return null;
        }
        Map<String, Object> params = RequestParamWraps.getParameterObjectMap(request, emptyAsNull, includePayload, unwrapSingleArray);
        return extractLocalesToBeans(supplier, params, action);
    }

    /**
     * Extract multilingual inputs from the given request to beans with full parameter control
     * <p>
     * Beans are created through the given class's no-argument constructor. The request is first
     * converted to a parameter map with the given options, then passed to
     * {@link #extractLocalesToBeans(Class, Map, BiConsumer)}. The action is applied after all
     * properties are set and before the bean is added to the result.
     *
     * @param clazz The bean class, must declare a no-argument constructor
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank parameter values as {@code null}
     * @param includePayload Whether to include JSON or XML payload parameters
     * @param unwrapSingleArray Whether to unwrap single-element arrays to plain values
     * @param action An optional action receiving the bean and its language tag, may be {@code null}
     *
     * @return One bean per language tag, or {@code null} when no locale input is found, the class
     *         is invalid, construction fails, or the action throws an exception
     */
    @Nullable
    public static <T> List<T> extractLocalesToBeans(@Nullable Class<T> clazz, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable BiConsumer<T, String> action) {
        if (clazz == null) {
            return null;
        }
        return extractLocalesToBeans(() -> ConstructorUtilsWraps.invokeConstructor(clazz), request, emptyAsNull, includePayload, unwrapSingleArray, action);
    }
}
