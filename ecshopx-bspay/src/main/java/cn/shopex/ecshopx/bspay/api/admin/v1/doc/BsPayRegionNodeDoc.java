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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；二级地区列表成功信封，对应运行时 {@code ApiResult.ok(List<Map>)}
 * （{@code BsPayRegionsListService.getRegions}：省（pid=0）+ children 市两层；
 * Redis bspay_regions 缓存命中原样返回，未命中查库回写）。
 * children 元素与父行同构（4 键，不再嵌套），用 ref 指向本 schema 避免自引用类型。
 */
@Schema(name = "BsPayRegionNode", description = "地区节点（4 键；省级行另含 children 市列表）")
public class BsPayRegionNodeDoc {

	@Schema(description = "地区 id", example = "1")
	public Long id;

	@Schema(description = "地区名称", example = "上海")
	public String area_name;

	@Schema(description = "父级 id（省级为 0）", example = "0")
	public Long pid;

	@Schema(description = "地区编码（六位码或九位码）", example = "310000")
	public String area_code;

	@ArraySchema(
			schema = @Schema(ref = "#/components/schemas/BsPayRegionNode"),
			arraySchema = @Schema(description = "下级市列表（仅省级行存在；元素为同构 4 键节点，无 children；无下级为 []）"))
	public List<Object> children;
}