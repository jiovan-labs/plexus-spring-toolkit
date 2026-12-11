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

package com.jiovan.plexus.spring.toolkit.audit;


import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.jiovan.plexus.spring.toolkit.annotation.EnableSecurityContextAuditor;
import com.jiovan.plexus.spring.toolkit.registrar.SecurityContextAuditorRegistrar;


/**
 * Tests for {@link com.jiovan.plexus.spring.toolkit.audit.SecurityContextAuditorAware}
 *
 * @author David Hsing
 */
class SecurityContextAuditorAwareTest {
    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @SuppressWarnings("SameParameterValue")
    private void setAuthentication(String name) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(name, "secret"));
    }

    @Test
    void defaultResolverUsesAuthenticationName() {
        setAuthentication("A");
        SecurityContextAuditorAware aware = new SecurityContextAuditorAware();
        Assertions.assertEquals("A", aware.getCurrentAuditor().orElse(null));
    }

    @Test
    void customResolverCanReturnId() {
        setAuthentication("A");
        AtomicReference<Authentication> seen = new AtomicReference<>();
        SecurityContextAuditorAware aware = new SecurityContextAuditorAware();
        aware.setResolver(authentication -> {
            seen.set(authentication);
            return "000";
        });
        Assertions.assertEquals("000", aware.getCurrentAuditor().orElse(null));
        Assertions.assertNotNull(seen.get());
        Assertions.assertEquals("A", seen.get().getName());
    }

    @Test
    void blankOrFailedResolverFallsBackToDefaultAuditor() {
        setAuthentication("A");
        SecurityContextAuditorAware aware = new SecurityContextAuditorAware();
        aware.setDefaultAuditor("[UNKNOWN]");
        aware.setResolver(authentication -> "  ");
        Assertions.assertEquals("[UNKNOWN]", aware.getCurrentAuditor().orElse(null));
        aware.setResolver(authentication -> {
            throw new IllegalStateException("failed");
        });
        Assertions.assertEquals("[UNKNOWN]", aware.getCurrentAuditor().orElse(null));
    }

    @Test
    void missingAuthenticationFallsBackToDefaultAuditor() {
        SecurityContextAuditorAware aware = new SecurityContextAuditorAware();
        aware.setDefaultAuditor("[UNKNOWN]");
        Assertions.assertEquals("[UNKNOWN]", aware.getCurrentAuditor().orElse(null));
    }

    @EnableSecurityContextAuditor
    static class ResolverConfig {
        @Bean
        SecurityContextAuditorResolver resolver() {
            return authentication -> "000";
        }
    }

    @Test
    void registrarInstallsResolverBean() {
        setAuthentication("A");
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(ResolverConfig.class)) {
            SecurityContextAuditorAware aware = context.getBean(SecurityContextAuditorRegistrar.AUDITOR_AWARE, SecurityContextAuditorAware.class);
            Assertions.assertEquals("000", aware.getCurrentAuditor().orElse(null));
        }
    }

    @EnableSecurityContextAuditor
    static class CustomAuditorConfig {
        @Bean
        AuditorAware<String> customAuditorAware() {
            return () -> Optional.of("custom");
        }
    }

    @Test
    void registrarBacksOffWhenAuditorAwareBeanExists() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(CustomAuditorConfig.class)) {
            Assertions.assertFalse(context.containsBean(SecurityContextAuditorRegistrar.AUDITOR_AWARE));
            Assertions.assertEquals(1, context.getBeansOfType(AuditorAware.class).size());
        }
    }
}
