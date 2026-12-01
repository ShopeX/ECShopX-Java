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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；地址树节点（省/市/区）。
 * 证据：{@code EspierAddressTreeApplicationService.toNode}（:77-85，id/value/label/parent_id/path）+ loadTreeFromDbAndWriteRedis（:122/125）追加 children；
 * coerceNodeNumericTypes（:153-167）id/value/parent_id 归一 long。children 递归引用本 schema（Java 类型 List&lt;Object&gt; 避免自引用栈溢出）。
 * 区级节点无 children 键；省直辖县级行政区划会被展开（expandDirectCountyAddresses）。
 */
@Schema(name = "EspierAddressNode")
public class EspierAddressNodeDoc {

	@Schema(description = "地区 ID（归一 long）", example = "110000")
	public Long id;

	@Schema(description = "地区 ID（同 id，归一 long；前端树组件 value）", example = "110000")
	public Long value;

	@Schema(description = "地区名称", example = "北京市")
	public String label;

	@Schema(description = "父级地区 ID（归一 long；省级为 0）", example = "0")
	public Long parent_id;

	@Schema(description = "地区路径", example = "110000")
	public String path;

	@ArraySchema(
			schema = @Schema(ref = "#/components/schemas/EspierAddressNode"),
			arraySchema = @Schema(description = "子级地址数组（省→市→区；区级节点无此键）"))
	public List<Object> children;
}