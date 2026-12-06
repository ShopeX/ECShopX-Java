/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；行政区划树节点（classpath static/district.json 原样透传）。
 * 证据：仓库资源文件全量扫描——省/市层恒 {value,label,children}，区县层恒 {value,label}（34 省节点，三层）。
 * **树形 children 禁自引用**：字段 List<Object> + @ArraySchema ref 指回本 schema（Jackson/springdoc 安全）。
 */
@Schema(name = "MembersFrontDistrictNode", description = "区划节点（value/label；省/市另含 children）")
public class MembersFrontDistrictNodeDoc {

	@Schema(description = "区划代码（字符串，如 110000）", example = "110000")
	public String value;

	@Schema(description = "区划名称", example = "北京市")
	public String label;

	@ArraySchema(arraySchema = @Schema(description = "下级区划数组（省→市→区县；**区县层无本键**）"),
			schema = @Schema(ref = "#/components/schemas/MembersFrontDistrictNode"))
	public List<Object> children;
}
