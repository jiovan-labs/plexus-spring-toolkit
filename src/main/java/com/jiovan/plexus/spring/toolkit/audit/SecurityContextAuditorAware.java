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
import jakarta.annotation.Nonnull;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.AuditorAware;
import com.jiovan.plexus.spring.toolkit.util.SecurityUtilsWraps;
import lombok.Getter;
import lombok.Setter;


/**
 * Implementation of {@link org.springframework.data.domain.AuditorAware} for resolving the current auditor
 * <p>
 * The auditor value is resolved from the current authentication by a {@link SecurityContextAuditorResolver}.
 * By default, the authentication name is used; install a custom resolver to return a stable identifier such
 * as a user id instead.
 *
 * @author David Hsing
 *
 * @see SecurityContextAuditorResolver
 * @see "https://docs.spring.io/spring-data/jpa/reference/auditing.html"
 */
@Getter
@Setter
public class SecurityContextAuditorAware implements AuditorAware<String> {
    private String defaultAuditor = StringUtils.EMPTY;
    private SecurityContextAuditorResolver resolver = SecurityUtilsWraps::getAuthenticationName;

    /**
     * Return the current auditor resolved from the security context.
     *
     * <p>Falls back to the configured default auditor, and then to an empty string,
     * when the resolver returns no usable value or throws an exception.
     *
     * @return An {@link Optional} containing the auditor value
     */
    @Nonnull
    @Override
    public Optional<String> getCurrentAuditor() {
        String resolved = null;
        try {
            resolved = resolver.resolve(SecurityUtilsWraps.getContextAuthentication(false));
        } catch (Exception ignored) {
        }
        return Optional.of(ObjectUtils.firstNonNull(StringUtils.trimToNull(resolved), defaultAuditor, StringUtils.EMPTY));
    }
}
