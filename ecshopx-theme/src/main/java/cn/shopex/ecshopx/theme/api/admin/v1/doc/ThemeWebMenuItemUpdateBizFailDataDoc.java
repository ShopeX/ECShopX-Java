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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑 Web 菜单项参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemeWebMenuItemUpdateBizFailData")
public class ThemeWebMenuItemUpdateBizFailDataDoc {

	@Schema(description = "错误文案：菜单项不存在（路径 id 空白/非整数按 0 查询，或行不存在/跨菜单/跨公司）/ parent_id 不能指向自身 / 父级菜单项不存在 / 菜单项名称不能为空", example = "parent_id 不能指向自身")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
