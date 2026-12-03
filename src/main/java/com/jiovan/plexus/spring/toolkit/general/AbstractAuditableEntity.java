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

package com.jiovan.plexus.spring.toolkit.general;


import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jiovan.plexus.common.toolkit.annotation.BeanCopyIgnore;
import com.jiovan.plexus.common.toolkit.validation.sequence.InsertUpdateSequence;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * Abstract jpa entity for Spring Data auditing
 *
 * @author David Hsing
 *
 * @see org.springframework.data.auditing.AuditingHandler
 */
@MappedSuperclass
@EntityListeners(value = AuditingEntityListener.class)
@Getter
@Setter
@ToString
@SuppressWarnings("unused")
public abstract class AbstractAuditableEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The user who created this entity.
     */
    @Column(name = "created_by", nullable = false, updatable = false, length = 40)
    @NotBlank(groups = InsertUpdateSequence.class)
    @Size(max = 40)
    @CreatedBy
    @JsonIgnore
    private String createdBy;

    /**
     * The time when this entity was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    @NotNull(groups = InsertUpdateSequence.class)
    @CreatedDate
    @JsonIgnore
    private LocalDateTime createdAt;

    /**
     * The user who last updated this entity.
     */
    @Column(name = "updated_by", nullable = false, length = 40)
    @NotBlank(groups = InsertUpdateSequence.class)
    @Size(max = 40)
    @LastModifiedBy
    @JsonIgnore
    private String updatedBy;

    /**
     * The time when this entity was last updated.
     */
    @Column(name = "updated_at", nullable = false)
    @NotNull(groups = InsertUpdateSequence.class)
    @LastModifiedDate
    @JsonIgnore
    private LocalDateTime updatedAt;

    /**
     * Whether to apply auditing when creating this entity.
     */
    @Transient
    @JsonIgnore
    @BeanCopyIgnore
    private Boolean auditCreating = Boolean.TRUE;

    /**
     * Whether to apply auditing when updating this entity.
     */
    @Transient
    @JsonIgnore
    @BeanCopyIgnore
    private Boolean auditUpdating = Boolean.TRUE;
}
