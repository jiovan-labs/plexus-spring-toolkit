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

package com.jiovan.plexus.spring.toolkit.cglib;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.cglib.core.DebuggingClassWriter;
import com.jiovan.plexus.common.toolkit.util.StackTraceWraps;
import lombok.extern.slf4j.Slf4j;
import lombok.Data;


/**
 * Tests for {@link com.jiovan.plexus.spring.toolkit.cglib.EnhancedBeanCopier}
 *
 * @author David Hsing
 */
@Slf4j
class EnhancedBeanCopierTest {
    @Test
    void copyIgnoreNullSource() throws IOException {
        String previous = System.getProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY);
        System.setProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY, debugDirectory().toString());
        try {
            SimpleStruct source = new SimpleStruct(), target = new SimpleStruct();
            source.setCode(200);
            target.setCode(500);
            target.setName("jiovan");
            EnhancedBeanCopier copier = EnhancedBeanCopier.create(SimpleStruct.class, SimpleStruct.class, true);
            copier.copy(source, target, (sourceValue, targetType, targetSetter, targetName, targetValue) -> sourceValue == null ? targetValue : sourceValue);
            log.info("{} = {}", StackTraceWraps.getExecutingMethodName(), target.getName());
            Assertions.assertEquals("jiovan", target.getName());
        } finally {
            if (previous == null) {
                System.clearProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY);
            } else {
                System.setProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY, previous);
            }
        }
    }

    private Path debugDirectory() throws IOException {
        Path current = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path project = current;
        while (project != null && !Files.isRegularFile(project.resolve("pom.xml"))) {
            project = project.getParent();
        }
        Path result = (project == null ? current : project).resolve("target").resolve("cglib");
        Files.createDirectories(result);
        return result;
    }

    @Data
    private static class SimpleStruct {
        private Integer code;
        private String name;
    }
}
