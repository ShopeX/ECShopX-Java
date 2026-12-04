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
 * 仅 OpenAPI 文档；Web 菜单详情 data（toMenuResponse 恒 6 键 + items 恒 7 键）。
 * created_at/updated_at 格式化 yyyy-MM-dd HH:mm:ss（null → null）。items 按 parent_id/sort/id 升序建树。
 */
@Schema(name = "ThemeWebMenuDetailData")
public class ThemeWebMenuDetailDataDoc {

	@Schema(description = "菜单ID", example = "5")
	public Long id;

	@Schema(description = "菜单名称", example = "主导航")
	public String name;

	@Schema(description = "菜单标识符（company 内唯一）", example = "main")
	public String key;

	@Schema(description = "状态（1=启用 0=禁用）", example = "1")
	public Integer status;

	@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss，可 null）", example = "2026-12-04 10:00:00")
	public String created_at;

	@Schema(description = "更新时间（yyyy-MM-dd HH:mm:ss，可 null）", example = "2026-12-04 12:00:00")
	public String updated_at;

	@Schema(description = "菜单项树（根节点数组，每节点恒 10 键；无项 []）")
	public java.util.List<ThemeWebMenuDetailNodeDoc> items;
}
