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


import java.util.Collection;
import java.util.Map;
import java.util.Set;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.ObjectUtils;
import com.jiovan.plexus.common.toolkit.constant.StringVariantConst;
import com.jiovan.plexus.common.toolkit.util.ArrayUtilsWraps;
import com.jiovan.plexus.common.toolkit.util.BeanUtilsWraps;
import com.jiovan.plexus.common.toolkit.util.CollectionPlainWraps;
import com.jiovan.plexus.common.toolkit.util.MapPlainWraps;
import com.jiovan.plexus.spring.toolkit.constant.BeanCopierConst;


/**
 * Utilities for populating request parameters
 * <p>
 * Methods suffixed with {@code Sheared} also skip fields carrying audit annotations ({@code CreatedBy}, {@code CreatedDate}, {@code LastModifiedBy}, {@code LastModifiedDate}), fields annotated with {@code BeanCopyIgnore} or {@code ViewTransferIgnore}, and the timestamp field for request-based methods.
 *
 * @author David Hsing
 */
@SuppressWarnings({"unused", "BooleanMethodIsAlwaysInverted", "UnusedReturnValue"})
public abstract class RequestPopulateWraps {
    /**
     * Populate parameters from the current context request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     */
    public static void popContextRequestParametersToBean(@Nullable Object bean) {
        popContextRequestParametersToBean(bean, false, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     */
    public static void popContextRequestParametersToBean(@Nullable Object bean, boolean emptyAsNull) {
        popContextRequestParametersToBean(bean, emptyAsNull, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     */
    public static void popContextRequestParametersToBean(@Nullable Object bean, boolean emptyAsNull, boolean includePayload) {
        popContextRequestParametersToBean(bean, emptyAsNull, includePayload, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     */
    public static void popContextRequestParametersToBean(@Nullable Object bean, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray) {
        popContextRequestParametersToBean(bean, emptyAsNull, includePayload, unwrapSingleArray, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popContextRequestParametersToBean(@Nullable Object bean, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable String... ignoredFields) {
        popContextRequestParametersToBean(bean, emptyAsNull, includePayload, unwrapSingleArray, ArrayUtilsWraps.asList(ignoredFields));
    }

    /**
     * Populate parameters from the current context request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popContextRequestParametersToBean(@Nullable Object bean, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable Collection<String> ignoredFields) {
        popRequestParametersToBean(bean, WebUtilsWraps.getContextServletRequest(), emptyAsNull, includePayload, unwrapSingleArray, ignoredFields);
    }

    /**
     * Populate parameters from the current context request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     */
    public static void popContextRequestParametersToBeanSheared(@Nullable Object bean) {
        popContextRequestParametersToBeanSheared(bean, false, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     */
    public static void popContextRequestParametersToBeanSheared(@Nullable Object bean, boolean emptyAsNull) {
        popContextRequestParametersToBeanSheared(bean, emptyAsNull, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     */
    public static void popContextRequestParametersToBeanSheared(@Nullable Object bean, boolean emptyAsNull, boolean includePayload) {
        popContextRequestParametersToBeanSheared(bean, emptyAsNull, includePayload, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     */
    public static void popContextRequestParametersToBeanSheared(@Nullable Object bean, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray) {
        popContextRequestParametersToBeanSheared(bean, emptyAsNull, includePayload, unwrapSingleArray, (Collection<String>) null);
    }

    /**
     * Populate parameters from the current context request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popContextRequestParametersToBeanSheared(@Nullable Object bean, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable String... ignoredFields) {
        popContextRequestParametersToBeanSheared(bean, emptyAsNull, includePayload, unwrapSingleArray, ArrayUtilsWraps.asList(ignoredFields));
    }

    /**
     * Populate parameters from the current context request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popContextRequestParametersToBeanSheared(@Nullable Object bean, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable Collection<String> ignoredFields) {
        popRequestParametersToBeanSheared(bean, WebUtilsWraps.getContextServletRequest(), emptyAsNull, includePayload, unwrapSingleArray, ignoredFields);
    }

    /**
     * Populate the given parameters into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param params The parameters, may be {@code null}
     */
    public static void popParametersToBean(@Nullable Object bean, @Nullable Map<String, Object> params) {
        popParametersToBean(bean, params, (Collection<String>) null);
    }

    /**
     * Populate the given parameters into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param params The parameters, may be {@code null}
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popParametersToBean(@Nullable Object bean, @Nullable Map<String, Object> params, @Nullable String... ignoredFields) {
        popParametersToBean(bean, params, ArrayUtilsWraps.asList(ignoredFields));
    }

    /**
     * Populate the given parameters into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param params The parameters, may be {@code null}
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popParametersToBean(@Nullable Object bean, @Nullable Map<String, Object> params, @Nullable Collection<String> ignoredFields) {
        if (bean == null || MapPlainWraps.isEmpty(params)) {
            return;
        }
        Map<String, Object> alias = MapPlainWraps.newHashMapIfNull(params);
        if (CollectionPlainWraps.isNotEmpty(ignoredFields)) {
            ignoredFields.forEach(alias::remove);
        }
        BeanUtilsWraps.mapToBeanQuietly(bean, alias);
    }

    /**
     * Populate the given parameters into the given bean, ignoring audit and annotated fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param params The parameters, may be {@code null}
     */
    public static void popParametersToBeanSheared(@Nullable Object bean, @Nullable Map<String, Object> params) {
        popParametersToBeanSheared(bean, params, (Collection<String>) null);
    }

    /**
     * Populate the given parameters into the given bean, ignoring audit and annotated fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param params The parameters, may be {@code null}
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popParametersToBeanSheared(@Nullable Object bean, @Nullable Map<String, Object> params, @Nullable String... ignoredFields) {
        popParametersToBeanSheared(bean, params, ArrayUtilsWraps.asList(ignoredFields));
    }

    /**
     * Populate the given parameters into the given bean, ignoring audit and annotated fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param params The parameters, may be {@code null}
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popParametersToBeanSheared(@Nullable Object bean, @Nullable Map<String, Object> params, @Nullable Collection<String> ignoredFields) {
        if (bean == null || MapPlainWraps.isEmpty(params)) {
            return;
        }
        Set<String> ignores = CollectionPlainWraps.newHashSetIfNull(ignoredFields);
        CollectionPlainWraps.addAllIfNotBlank(ignores, ReflectionUtilsWraps.getFieldNamesWithAnyAnnotationsToSet(bean.getClass(), BeanCopierConst.IGNORABLE_ANNOTATIONS));
        popParametersToBean(bean, params, ignores);
    }

    /**
     * Populate parameters from the given request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     */
    public static void popRequestParametersToBean(@Nullable Object bean, @Nullable HttpServletRequest request) {
        popRequestParametersToBean(bean, request, false, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     */
    public static void popRequestParametersToBean(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull) {
        popRequestParametersToBean(bean, request, emptyAsNull, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     */
    public static void popRequestParametersToBean(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload) {
        popRequestParametersToBean(bean, request, emptyAsNull, includePayload, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     */
    public static void popRequestParametersToBean(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray) {
        popRequestParametersToBean(bean, request, emptyAsNull, includePayload, unwrapSingleArray, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popRequestParametersToBean(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable String... ignoredFields) {
        popRequestParametersToBean(bean, request, emptyAsNull, includePayload, unwrapSingleArray, ArrayUtilsWraps.asList(ignoredFields));
    }

    /**
     * Populate parameters from the given request into the given bean.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popRequestParametersToBean(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable Collection<String> ignoredFields) {
        if (ObjectUtils.anyNull(bean, request)) {
            return;
        }
        Map<String, Object> map = RequestParamWraps.getParameterObjectMap(request, emptyAsNull, includePayload, unwrapSingleArray);
        if (MapPlainWraps.isEmpty(map)) {
            return;
        }
        if (CollectionPlainWraps.isNotEmpty(ignoredFields)) {
            ignoredFields.forEach(map::remove);
        }
        BeanUtilsWraps.mapToBeanQuietly(bean, map);
    }

    /**
     * Populate parameters from the given request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     */
    public static void popRequestParametersToBeanSheared(@Nullable Object bean, @Nullable HttpServletRequest request) {
        popRequestParametersToBeanSheared(bean, request, false, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     */
    public static void popRequestParametersToBeanSheared(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull) {
        popRequestParametersToBeanSheared(bean, request, emptyAsNull, false, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     */
    public static void popRequestParametersToBeanSheared(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload) {
        popRequestParametersToBeanSheared(bean, request, emptyAsNull, includePayload, false, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     */
    public static void popRequestParametersToBeanSheared(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray) {
        popRequestParametersToBeanSheared(bean, request, emptyAsNull, includePayload, unwrapSingleArray, (Collection<String>) null);
    }

    /**
     * Populate parameters from the given request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popRequestParametersToBeanSheared(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable String... ignoredFields) {
        popRequestParametersToBeanSheared(bean, request, emptyAsNull, includePayload, unwrapSingleArray, ArrayUtilsWraps.asList(ignoredFields));
    }

    /**
     * Populate parameters from the given request into the given bean, ignoring audit, annotated and timestamp fields.
     *
     * @param bean The target bean to populate, may be {@code null}
     * @param request The HTTP request, may be {@code null}
     * @param emptyAsNull Whether to treat blank strings as {@code null}
     * @param includePayload Whether to include the request payload (e.g. a JSON body) in the parameters
     * @param unwrapSingleArray Whether to unwrap a single-element array into a plain value, e.g. {@code ["picker"]} becomes {@code "picker"}; useful for values sent by the ant-design-mobile Picker component, which always submits an array
     * @param ignoredFields The field names to ignore, may be {@code null}
     */
    public static void popRequestParametersToBeanSheared(@Nullable Object bean, @Nullable HttpServletRequest request, boolean emptyAsNull, boolean includePayload, boolean unwrapSingleArray, @Nullable Collection<String> ignoredFields) {
        if (ObjectUtils.anyNull(bean, request)) {
            return;
        }
        Set<String> ignores = CollectionPlainWraps.newHashSetIfNull(ignoredFields);
        ignores.add(StringVariantConst.TIMESTAMP);
        CollectionPlainWraps.addAllIfNotBlank(ignores, ReflectionUtilsWraps.getFieldNamesWithAnyAnnotationsToSet(bean.getClass(), BeanCopierConst.IGNORABLE_ANNOTATIONS));
        popRequestParametersToBean(bean, request, emptyAsNull, includePayload, unwrapSingleArray, ignores);
    }
}
