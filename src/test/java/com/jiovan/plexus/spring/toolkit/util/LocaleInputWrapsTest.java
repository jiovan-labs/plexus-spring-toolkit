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


import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.jiovan.plexus.common.toolkit.util.StackTraceWraps;
import lombok.extern.slf4j.Slf4j;
import lombok.Getter;
import lombok.Setter;


/**
 * Tests for {@link com.jiovan.plexus.spring.toolkit.util.LocaleInputWraps}
 *
 * @author David Hsing
 */
@Slf4j
class LocaleInputWrapsTest {
    private MockHttpServletRequest createRegularRequest() {
        MockHttpServletRequest result = new MockHttpServletRequest();
        result.setParameter("organName", "总部");
        result.setParameter("organName__en-US", "Head Office");
        result.setParameter("organName__zh-CN", "总部");
        result.setParameter("organName__zh-TW", "總部");
        result.setParameter("organAbbr__en-US", "HQ");
        result.setParameter("organAbbr__zh-CN", "总部缩写");
        result.setParameter("organAbbr__zh-TW", "總部縮寫");
        result.setParameter("organName__0", "zero");
        result.setParameter("unknownProperty__en-US", "ignored");
        return result;
    }

    private MockHttpServletRequest createEmptyRequest() {
        MockHttpServletRequest result = new MockHttpServletRequest();
        result.setParameter("organName", "总部");
        result.setParameter("organName__0", "zero");
        return result;
    }

    private MockHttpServletRequest createPayloadRequest() {
        MockHttpServletRequest result = new MockHttpServletRequest();
        result.setContentType("application/json");
        result.setCharacterEncoding(StandardCharsets.UTF_8.name());
        result.setContent("{\"organName__en-US\":\"Head Office\",\"organName__zh-CN\":[\"总部\"]}".getBytes(StandardCharsets.UTF_8));
        return result;
    }

    private Table<String, String, String> createTransferTable() {
        Table<String, String, String> result = HashBasedTable.create();
        result.put("organName", "en-US", "Head Office");
        result.put("organName", "zh-CN", "总部");
        result.put("organName", "zh-TW", "總部");
        result.put("organAbbr", "en-US", "HQ");
        result.put("organAbbr", "zh-CN", "总部缩写");
        result.put("organAbbr", "zh-TW", "總部縮寫");
        result.put("unknownProperty", "en-US", "ignored");
        return result;
    }

    private void assertBeansWithLangTag(List<LocaleBean> beans) {
        Assertions.assertNotNull(beans);
        Assertions.assertEquals(3, beans.size());
        Assertions.assertTrue(beans.stream().anyMatch(bean -> "en-US".equals(bean.getLangTag()) && "Head Office".equals(bean.getOrganName()) && "HQ".equals(bean.getOrganAbbr())));
        Assertions.assertTrue(beans.stream().anyMatch(bean -> "zh-CN".equals(bean.getLangTag()) && "总部".equals(bean.getOrganName()) && "总部缩写".equals(bean.getOrganAbbr())));
        Assertions.assertTrue(beans.stream().anyMatch(bean -> "zh-TW".equals(bean.getLangTag()) && "總部".equals(bean.getOrganName()) && "總部縮寫".equals(bean.getOrganAbbr())));
    }

    @Test
    void collectLocalesToTable() {
        Table<String, String, String> regular = LocaleInputWraps.collectLocalesToTable(createRegularRequest(), true, false, false);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), regular);
        Assertions.assertNotNull(regular);
        Assertions.assertEquals(7, regular.size());
        Assertions.assertEquals(3, regular.columnKeySet().size());
        Assertions.assertEquals("Head Office", regular.get("organName", "en-US"));
        Assertions.assertEquals("总部", regular.get("organName", "zh-CN"));
        Assertions.assertEquals("總部", regular.get("organName", "zh-TW"));
        Assertions.assertEquals("HQ", regular.get("organAbbr", "en-US"));
        Assertions.assertEquals("ignored", regular.get("unknownProperty", "en-US"));
        Assertions.assertNull(regular.get("organName", "0"));

        Table<String, String, String> noPayload = LocaleInputWraps.collectLocalesToTable(createPayloadRequest(), false, false, false);
        Assertions.assertNull(noPayload);

        Table<String, String, String> noUnwrap = LocaleInputWraps.collectLocalesToTable(createPayloadRequest(), false, true, false);
        Assertions.assertNotNull(noUnwrap);
        Assertions.assertEquals(1, noUnwrap.size());
        Assertions.assertEquals("Head Office", noUnwrap.get("organName", "en-US"));
        Assertions.assertNull(noUnwrap.get("organName", "zh-CN"));

        Table<String, String, String> unwrap = LocaleInputWraps.collectLocalesToTable(createPayloadRequest(), false, true, true);
        Assertions.assertNotNull(unwrap);
        Assertions.assertEquals(2, unwrap.size());
        Assertions.assertEquals("总部", unwrap.get("organName", "zh-CN"));

        Assertions.assertNull(LocaleInputWraps.collectLocalesToTable(null, false, false, false));
    }

    @Test
    void transferTableToBeans() {
        Table<String, String, String> table = createTransferTable();
        List<LocaleBean> bySupplier = LocaleInputWraps.transferTableToBeans(LocaleBean::new, table, LocaleBean::setLangTag);
        List<LocaleBean> byClass = LocaleInputWraps.transferTableToBeans(LocaleBean.class, table, LocaleBean::setLangTag);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), bySupplier);
        assertBeansWithLangTag(bySupplier);
        assertBeansWithLangTag(byClass);

        List<LocaleBean> noAction = LocaleInputWraps.transferTableToBeans(LocaleBean::new, table, null);
        Assertions.assertNotNull(noAction);
        Assertions.assertEquals(3, noAction.size());
        Assertions.assertTrue(noAction.stream().noneMatch(bean -> bean.getLangTag() != null));

        Assertions.assertNull(LocaleInputWraps.transferTableToBeans((Supplier<LocaleBean>) null, table, null));
        Assertions.assertNull(LocaleInputWraps.transferTableToBeans((Class<LocaleBean>) null, table, null));
        Assertions.assertNull(LocaleInputWraps.transferTableToBeans(LocaleBean::new, null, null));
        Assertions.assertNull(LocaleInputWraps.transferTableToBeans(LocaleBean::new, HashBasedTable.create(), null));
        Assertions.assertNull(LocaleInputWraps.transferTableToBeans(NoDefaultConstructorBean.class, table, null));
        Assertions.assertNull(LocaleInputWraps.transferTableToBeans(() -> null, table, null));
        Assertions.assertNull(LocaleInputWraps.transferTableToBeans(() -> {
            throw new IllegalStateException("failed");
        }, table, null));
        Assertions.assertNull(LocaleInputWraps.transferTableToBeans(LocaleBean::new, table, (bean, langTag) -> {
            throw new IllegalStateException("failed");
        }));
    }

    @Test
    void extractLocalesToBeans() {
        List<LocaleBean> bySupplier = LocaleInputWraps.extractLocalesToBeans(LocaleBean::new, createRegularRequest(), true, false, false, LocaleBean::setLangTag);
        List<LocaleBean> byClass = LocaleInputWraps.extractLocalesToBeans(LocaleBean.class, createRegularRequest(), true, false, false, LocaleBean::setLangTag);
        log.info("{}: {}", StackTraceWraps.getExecutingMethodName(), bySupplier);
        assertBeansWithLangTag(bySupplier);
        assertBeansWithLangTag(byClass);

        List<LocaleBean> fromPayload = LocaleInputWraps.extractLocalesToBeans(LocaleBean.class, createPayloadRequest(), false, true, true, LocaleBean::setLangTag);
        Assertions.assertNotNull(fromPayload);
        Assertions.assertEquals(2, fromPayload.size());
        Assertions.assertTrue(fromPayload.stream().anyMatch(bean -> "en-US".equals(bean.getLangTag()) && "Head Office".equals(bean.getOrganName())));
        Assertions.assertTrue(fromPayload.stream().anyMatch(bean -> "zh-CN".equals(bean.getLangTag()) && "总部".equals(bean.getOrganName())));

        Assertions.assertNull(LocaleInputWraps.extractLocalesToBeans((Supplier<LocaleBean>) null, createRegularRequest(), true, false, false, null));
        Assertions.assertNull(LocaleInputWraps.extractLocalesToBeans((Class<LocaleBean>) null, createRegularRequest(), true, false, false, null));
        Assertions.assertNull(LocaleInputWraps.extractLocalesToBeans(LocaleBean.class, null, true, false, false, null));
        Assertions.assertNull(LocaleInputWraps.extractLocalesToBeans(LocaleBean.class, createEmptyRequest(), true, false, false, null));
        Assertions.assertNull(LocaleInputWraps.extractLocalesToBeans(NoDefaultConstructorBean.class, createRegularRequest(), true, false, false, null));
        Assertions.assertNull(LocaleInputWraps.extractLocalesToBeans(LocaleBean.class, createRegularRequest(), true, false, false, (bean, langTag) -> {
            throw new IllegalStateException("failed");
        }));
    }

    @Getter
    @Setter
    public static class LocaleBean {
        private String langTag;
        private String organName;
        private String organAbbr;
    }

    public static class NoDefaultConstructorBean {
        @SuppressWarnings("unused")
        public NoDefaultConstructorBean(String value) {
        }
    }
}
