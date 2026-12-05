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


import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UrlPathHelper;
import com.jiovan.plexus.common.toolkit.util.StackTraceWraps;
import com.jiovan.plexus.common.toolkit.util.StringUtilsWraps;
import lombok.extern.slf4j.Slf4j;


/**
 * Tests for {@link com.jiovan.plexus.spring.toolkit.util.UriUtilsWraps}
 *
 * @author David Hsing
 */
@Slf4j
class UriUtilsWrapsTest {
    private static final String QUERY_STRING = "param1=value1&param2=value2";
    private static final String QUERY_URI = "https://foo.com/bar/path/page?" + QUERY_STRING + "#fragment";
    private static final String PARAMS_URI = "https://foo.com/bar?param1=value1&param1=value2";

    private MockHttpServletRequest createRequest() {
        MockHttpServletRequest result = new MockHttpServletRequest();
        result.setScheme("https");
        result.setServerName("foo.com");
        result.setServerPort(8443);
        result.setContextPath("/app");
        result.setServletPath("/api");
        result.setRequestURI("/app/api/bar");
        result.setQueryString(QUERY_STRING);
        return result;
    }

    @Test
    void decodeUrl() {
        String result = UriUtilsWraps.decodeUrl("hello+world%20again");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("hello world again", result);
        Assertions.assertNull(UriUtilsWraps.decodeUrl(null));
        Assertions.assertNull(UriUtilsWraps.decodeUrl(""));
    }

    @Test
    void decodeUrlWithCharset() {
        String result = UriUtilsWraps.decodeUrl("%E4%B8%AD%E6%96%87", StandardCharsets.UTF_8);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("中文", result);
        Assertions.assertNull(UriUtilsWraps.decodeUrl(null, StandardCharsets.UTF_8));
    }

    @Test
    void encodeUrl() {
        String result = UriUtilsWraps.encodeUrl("hello world");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("hello+world", result);
        Assertions.assertNull(UriUtilsWraps.encodeUrl(null));
        Assertions.assertNull(UriUtilsWraps.encodeUrl(""));
    }

    @Test
    void encodeUrlWithCharset() {
        String result = UriUtilsWraps.encodeUrl("中文", StandardCharsets.UTF_8);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("%E4%B8%AD%E6%96%87", result);
        Assertions.assertNull(UriUtilsWraps.encodeUrl(null, StandardCharsets.UTF_8));
    }

    @Test
    void getContextPath() {
        String result = UriUtilsWraps.getContextPath(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/app", result);
        Assertions.assertNull(UriUtilsWraps.getContextPath(null));
    }

    @Test
    void getContextPathWithEndSlash() {
        Assertions.assertEquals("/app/", UriUtilsWraps.getContextPath(createRequest(), true));
        Assertions.assertEquals("/app", UriUtilsWraps.getContextPath(createRequest(), false));
        Assertions.assertNull(UriUtilsWraps.getContextPath(null, true));
    }

    @Test
    void getContextPathOriginally() {
        String result = UriUtilsWraps.getContextPathOriginally(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/app", result);
        Assertions.assertNull(UriUtilsWraps.getContextPathOriginally(null));
    }

    @Test
    void getContextPathOriginallyWithEndSlash() {
        Assertions.assertEquals("/app/", UriUtilsWraps.getContextPathOriginally(createRequest(), true));
        Assertions.assertEquals("/app", UriUtilsWraps.getContextPathOriginally(createRequest(), false));
        Assertions.assertNull(UriUtilsWraps.getContextPathOriginally(null, true));
    }

    @Test
    void getSchemaHost() {
        String result = UriUtilsWraps.getSchemaHost(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://foo.com", result);
        Assertions.assertNull(UriUtilsWraps.getSchemaHost(null));
    }

    @Test
    void getSchemaHostPort() {
        String result = UriUtilsWraps.getSchemaHostPort(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://foo.com:8443", result);
        Assertions.assertNull(UriUtilsWraps.getSchemaHostPort(null));
    }

    @Test
    void getSchemaHostPortContext() {
        String result = UriUtilsWraps.getSchemaHostPortContext(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://foo.com:8443/app", result);
        Assertions.assertNull(UriUtilsWraps.getSchemaHostPortContext(null));
    }

    @Test
    void getQueryParamAsStringFromUri() {
        String result = UriUtilsWraps.getQueryParamAsStringFromUri(QUERY_URI, "param1");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("value1", result);
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringFromUri((String) null, "param1"));
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringFromUri(QUERY_URI, " "));
    }

    @Test
    void getQueryParamAsStringFromUriObject() {
        String result = UriUtilsWraps.getQueryParamAsStringFromUri(URI.create(QUERY_URI), "param2");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("value2", result);
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringFromUri((URI) null, "param1"));
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringFromUri(URI.create(QUERY_URI), null));
    }

    @Test
    void getQueryParamAsStringFromUrl() {
        String result = UriUtilsWraps.getQueryParamAsStringFromUrl(QUERY_URI, "param1");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("value1", result);
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringFromUrl(null, "param1"));
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringFromUrl(QUERY_URI, ""));
    }

    @Test
    void getQueryParamAsStringsFromUri() {
        String[] result = UriUtilsWraps.getQueryParamAsStringsFromUri(PARAMS_URI, "param1");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), java.util.Arrays.toString(result));
        Assertions.assertArrayEquals(new String[]{"value1", "value2"}, result);
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringsFromUri((String) null, "param1"));
    }

    @Test
    void getQueryParamAsStringsFromUriObject() {
        String[] result = UriUtilsWraps.getQueryParamAsStringsFromUri(URI.create(PARAMS_URI), "param1");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), java.util.Arrays.toString(result));
        Assertions.assertArrayEquals(new String[]{"value1", "value2"}, result);
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringsFromUri((URI) null, "param1"));
    }

    @Test
    void getQueryParamAsStringsFromUrl() {
        String[] result = UriUtilsWraps.getQueryParamAsStringsFromUrl(PARAMS_URI, "param1");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), java.util.Arrays.toString(result));
        Assertions.assertArrayEquals(new String[]{"value1", "value2"}, result);
        Assertions.assertNull(UriUtilsWraps.getQueryParamAsStringsFromUrl(null, "param1"));
    }

    @Test
    void getQueryParamsFromUri() {
        MultiValueMap<String, String> result = UriUtilsWraps.getQueryParamsFromUri(PARAMS_URI);
        Assertions.assertNotNull(result);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result.size());
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("value1", result.getFirst("param1"));
        Assertions.assertNull(UriUtilsWraps.getQueryParamsFromUri((String) null));
        Assertions.assertNull(UriUtilsWraps.getQueryParamsFromUri(" "));
    }

    @Test
    void getQueryParamsFromUriObject() {
        MultiValueMap<String, String> result = UriUtilsWraps.getQueryParamsFromUri(URI.create(PARAMS_URI));
        Assertions.assertNotNull(result);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result.size());
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("value1", result.getFirst("param1"));
        Assertions.assertNull(UriUtilsWraps.getQueryParamsFromUri((URI) null));
    }

    @Test
    void getQueryParamsFromUrl() {
        MultiValueMap<String, String> result = UriUtilsWraps.getQueryParamsFromUrl(QUERY_URI);
        Assertions.assertNotNull(result);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result.size());
        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("value1", result.getFirst("param1"));
        Assertions.assertEquals("value2", result.getFirst("param2"));
        Assertions.assertNull(UriUtilsWraps.getQueryParamsFromUrl(null));
        Assertions.assertNull(UriUtilsWraps.getQueryParamsFromUrl(" "));
    }

    @Test
    void getQueryString() {
        String result = UriUtilsWraps.getQueryString(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals(QUERY_STRING, result);
        Assertions.assertNull(UriUtilsWraps.getQueryString(null));
    }

    @Test
    void getQueryStringOriginally() {
        String result = UriUtilsWraps.getQueryStringOriginally(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals(QUERY_STRING, result);
        Assertions.assertNull(UriUtilsWraps.getQueryStringOriginally(null));
    }

    @Test
    void getRequestUri() {
        String result = UriUtilsWraps.getRequestUri(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/app/api/bar", result);
        Assertions.assertNull(UriUtilsWraps.getRequestUri(null));
    }

    @Test
    void getRequestUriOriginally() {
        String result = UriUtilsWraps.getRequestUriOriginally(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/app/api/bar", result);
        Assertions.assertNull(UriUtilsWraps.getRequestUriOriginally(null));
    }

    @Test
    void getRequestUriQueryString() {
        String result = UriUtilsWraps.getRequestUriQueryString(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/app/api/bar?" + QUERY_STRING, result);
        Assertions.assertNull(UriUtilsWraps.getRequestUriQueryString(null));
    }

    @Test
    void getRequestUriQueryStringOriginally() {
        String result = UriUtilsWraps.getRequestUriQueryStringOriginally(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/app/api/bar?" + QUERY_STRING, result);
        Assertions.assertNull(UriUtilsWraps.getRequestUriQueryStringOriginally(null));
    }

    @Test
    void getRequestUrl() {
        String result = UriUtilsWraps.getRequestUrl(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://foo.com:8443/app/api/bar", result);
        Assertions.assertNull(UriUtilsWraps.getRequestUrl(null));
    }

    @Test
    void getRequestUrlQueryString() {
        String result = UriUtilsWraps.getRequestUrlQueryString(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://foo.com:8443/app/api/bar?" + QUERY_STRING, result);
        Assertions.assertNull(UriUtilsWraps.getRequestUrlQueryString(null));
    }

    @Test
    void getServletPath() {
        String result = UriUtilsWraps.getServletPath(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/api", result);
        Assertions.assertNull(UriUtilsWraps.getServletPath(null));
    }

    @Test
    void getServletPathOriginally() {
        String result = UriUtilsWraps.getServletPathOriginally(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/api", result);
        Assertions.assertNull(UriUtilsWraps.getServletPathOriginally(null));
    }

    @Test
    void getServletPathQueryString() {
        String result = UriUtilsWraps.getServletPathQueryString(createRequest());
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("/api?" + QUERY_STRING, result);
        Assertions.assertNull(UriUtilsWraps.getServletPathQueryString(null));
    }

    @Test
    void ofUrlPathHelperWithCharset() {
        UrlPathHelper result = UriUtilsWraps.ofUrlPathHelper(StandardCharsets.UTF_8);
        String decoded = result.decodeRequestString(createRequest(), "%E4%B8%AD%E6%96%87");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), decoded);
        Assertions.assertEquals("中文", decoded);
        Assertions.assertNotNull(UriUtilsWraps.ofUrlPathHelper((java.nio.charset.Charset) null));
    }

    @Test
    void ofUrlPathHelperWithString() {
        UrlPathHelper result = UriUtilsWraps.ofUrlPathHelper("UTF-8");
        String decoded = result.decodeRequestString(createRequest(), "%E4%B8%AD%E6%96%87");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), decoded);
        Assertions.assertEquals("中文", decoded);
        Assertions.assertNotNull(UriUtilsWraps.ofUrlPathHelper((String) null));
    }

    @Test
    void ofUriComponentsFromUri() {
        UriComponents result = UriUtilsWraps.ofUriComponentsFromUri(QUERY_URI);
        Assertions.assertNotNull(result);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result.getScheme());
        Assertions.assertEquals("https", result.getScheme());
        Assertions.assertEquals("foo.com", result.getHost());
        Assertions.assertNull(UriUtilsWraps.ofUriComponentsFromUri((String) null));
        Assertions.assertNull(UriUtilsWraps.ofUriComponentsFromUri(" "));
    }

    @Test
    void ofUriComponentsFromUriObject() {
        UriComponents result = UriUtilsWraps.ofUriComponentsFromUri(URI.create(QUERY_URI));
        Assertions.assertNotNull(result);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result.getScheme());
        Assertions.assertEquals("https", result.getScheme());
        Assertions.assertEquals("foo.com", result.getHost());
        Assertions.assertNull(UriUtilsWraps.ofUriComponentsFromUri((URI) null));
    }

    @Test
    void ofUriComponentsFromUrl() {
        UriComponents result = java.util.Objects.requireNonNull(UriUtilsWraps.ofUriComponentsFromUrl(QUERY_URI));
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result.getScheme());
        Assertions.assertEquals("https", result.getScheme());
        Assertions.assertEquals("foo.com", result.getHost());
        Assertions.assertNull(UriUtilsWraps.ofUriComponentsFromUrl(null));
        Assertions.assertNull(UriUtilsWraps.ofUriComponentsFromUrl(" "));
    }

    @Test
    void replaceSchemaHost() {
        String result = UriUtilsWraps.replaceSchemaHost(QUERY_URI, "https://bar.net");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertTrue(StringUtilsWraps.startsWith(result, "https://bar.net"));
        Assertions.assertEquals("https://bar.net/bar/path/page?" + QUERY_STRING + "#fragment", result);
    }

    @Test
    void replaceSchemaHostWithParserType() {
        String result = UriUtilsWraps.replaceSchemaHost(
                QUERY_URI, UriComponentsBuilder.ParserType.RFC, "https://bar.net", UriComponentsBuilder.ParserType.RFC);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://bar.net/bar/path/page?" + QUERY_STRING + "#fragment", result);
    }

    @Test
    void replaceSchemaHostPort() {
        String result = UriUtilsWraps.replaceSchemaHostPort(QUERY_URI, "https://bar.net:8080");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertTrue(StringUtilsWraps.startsWith(result, "https://bar.net:8080"));
        Assertions.assertEquals("https://bar.net:8080/bar/path/page?" + QUERY_STRING + "#fragment", result);
    }

    @Test
    void replaceSchemaHostPortWithParserType() {
        String result = UriUtilsWraps.replaceSchemaHostPort(
                QUERY_URI, UriComponentsBuilder.ParserType.RFC, "https://bar.net:8080", UriComponentsBuilder.ParserType.RFC);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://bar.net:8080/bar/path/page?" + QUERY_STRING + "#fragment", result);
    }

    @Test
    void replaceSchemaHostPortPath() {
        String result = UriUtilsWraps.replaceSchemaHostPortPath(QUERY_URI, "https://bar.net:8080/new/path");
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://bar.net:8080/new/path/bar/path/page?" + QUERY_STRING + "#fragment", result);
    }

    @Test
    void replaceSchemaHostPortPathWithParserType() {
        String result = UriUtilsWraps.replaceSchemaHostPortPath(
                QUERY_URI, UriComponentsBuilder.ParserType.RFC, "https://bar.net:8080/new/path", UriComponentsBuilder.ParserType.RFC);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), result);
        Assertions.assertEquals("https://bar.net:8080/new/path/bar/path/page?" + QUERY_STRING + "#fragment", result);
    }
}
