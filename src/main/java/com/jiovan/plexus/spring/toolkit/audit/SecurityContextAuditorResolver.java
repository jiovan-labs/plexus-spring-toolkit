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


import jakarta.annotation.Nullable;
import org.springframework.security.core.Authentication;


/**
 * Resolver that extracts the auditor value from the current authentication
 * <p>
 * Implementations commonly return a stable user identifier, such as a database id or a JWT
 * subject, instead of a mutable display name.
 *
 * @author David Hsing
 *
 * @see SecurityContextAuditorAware
 */
@FunctionalInterface
public interface SecurityContextAuditorResolver {
    /**
     * Resolve the auditor value from the given authentication.
     *
     * @param authentication The current authentication, may be {@code null}
     *
     * @return The auditor value, or {@code null} when it cannot be resolved
     */
    @Nullable
    String resolve(@Nullable Authentication authentication);
}
