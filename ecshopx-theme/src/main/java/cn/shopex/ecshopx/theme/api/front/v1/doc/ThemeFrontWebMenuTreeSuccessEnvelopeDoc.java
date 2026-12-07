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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；Web 导航菜单树成功信封（**标准 ApiResult**，theme front
 * WebMenuFrontController.byKey → WebMenuFrontReadService.byKey）。
 *
 * <p>data 恒 4 键 {id, name, key, items}；items 为**顶层节点数组**（节点恒 8 键，children 递归）。
 * 菜单按 (company_id, key, status=1) 查；查无 → 嵌入 422「菜单不存在」。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ThemeFrontWebMenuTreeSuccessEnvelope",
		description = "Web 导航菜单树成功信封（标准 ApiResult；data 恒 4 键）")
public class ThemeFrontWebMenuTreeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "菜单与菜单项树（恒 4 键）")
	public ThemeFrontWebMenuTreeDataDoc data;

	@Schema(name = "ThemeFrontWebMenuTreeData", description = "菜单与菜单项树（4 键）")
	public static class ThemeFrontWebMenuTreeDataDoc {

		@Schema(description = "菜单 ID", example = "7")
		public Long id;

		@Schema(description = "菜单名称", example = "顶部导航")
		public String name;

		@Schema(description = "菜单标识符（与路径 key 一致）", example = "header")
		public String key;

		@Schema(description = "顶层菜单项（无启用项 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "顶层节点数组"),
				schema = @Schema(implementation = ThemeFrontWebMenuNodeDoc.class))
		public List<ThemeFrontWebMenuNodeDoc> items;
	}
}
