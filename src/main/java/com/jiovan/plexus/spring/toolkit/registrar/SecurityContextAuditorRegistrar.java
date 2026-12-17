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
import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DeferredImportSelector;
import org.springframework.context.annotation.ImportAware;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.data.domain.AuditorAware;
import com.jiovan.plexus.spring.toolkit.annotation.EnableSecurityContextAuditor;
import com.jiovan.plexus.spring.toolkit.audit.SecurityContextAuditorAware;
import com.jiovan.plexus.spring.toolkit.audit.SecurityContextAuditorResolver;


/**
 * Deferred registrar of a {@link com.jiovan.plexus.spring.toolkit.audit.SecurityContextAuditorAware}
 * <p>
 * Deferred registration ensures that user-declared {@link AuditorAware} beans are known before the
 * conditional bean is evaluated.
 *
 * @author David Hsing
 */
public class SecurityContextAuditorRegistrar implements DeferredImportSelector {
    /**
     * The bean name of the security context auditor aware instance.
     */
    public static final String AUDITOR_AWARE = "securityContextAuditorAware";    // $NON-NLS-1$

    /**
     * The annotation type that enables this registrar.
     */
    private static final Class<? extends Annotation> ANNOTATION = EnableSecurityContextAuditor.class;

    @Nonnull
    @Override
    public String[] selectImports(@Nonnull AnnotationMetadata importingClassMetadata) {
        return new String[]{SecurityContextAuditorConfiguration.class.getName()};
    }

    /**
     * Configuration that actually declares the auditor aware bean.
     */
    @Configuration(proxyBeanMethods = false)
    static class SecurityContextAuditorConfiguration implements ImportAware {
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
            attributes = AnnotationAttributes.fromMap(metadata.getAnnotationAttributes(ANNOTATION.getName()));
            if (attributes == null) {
                throw new IllegalArgumentException(String.format("@%s is not present on importing class: %s", ANNOTATION.getSimpleName(), metadata.getClassName()));    // $NON-NLS-1$
            }
        }

        /**
         * Create the security-context based auditor aware bean with the configured default auditor.
         * <p>
         * The first ordered {@link SecurityContextAuditorResolver} bean, if any, is installed to allow
         * callers to resolve a stable auditor value such as a user id.
         *
         * @param resolvers The available auditor resolvers
         *
         * @return The configured auditor aware bean
         */
        @Bean(name = AUDITOR_AWARE)
        @ConditionalOnMissingBean(value = String.class, parameterizedContainer = AuditorAware.class)
        public AuditorAware<String> securityContextAuditorAware(@Nonnull ObjectProvider<SecurityContextAuditorResolver> resolvers) {
            SecurityContextAuditorAware result = new SecurityContextAuditorAware();
            result.setDefaultAuditor(attributes.getString("defaultAuditor"));    // $NON-NLS-1$
            resolvers.orderedStream().findFirst().ifPresent(result::setResolver);
            return result;
        }
    }
}
