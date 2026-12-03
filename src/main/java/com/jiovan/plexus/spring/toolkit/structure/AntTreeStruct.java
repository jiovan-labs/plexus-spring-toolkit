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

package com.jiovan.plexus.spring.toolkit.structure;


import java.io.Serial;
import com.jiovan.plexus.common.toolkit.structure.ChildrenTreeStruct;
import lombok.experimental.Accessors;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;






/**
 * Structure for Tree of Ant Design
 *
 * @author David Hsing
 *
 * @see "https://ant.design/components/tree"
 */
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
@SuppressWarnings("unused")
public class AntTreeStruct extends ChildrenTreeStruct<AntTreeStruct> {
    @Serial
    private static final long serialVersionUID = 1L;

    private String key;
    private Boolean checkable;
    private Boolean disableCheckbox;
    private Boolean disabled;
    private String icon;
    private Boolean isLeaf;
    private Boolean selectable;
    private String title;
    private String value;
}
