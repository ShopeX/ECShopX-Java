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
 * 仅 OpenAPI 文档；编辑 Web 菜单项成功行（toFlatResponse 恒 12 键平铺，无 children）。
 * link_extra 解码为对象/数组（空白/非法/标量 → []）；时间 yyyy-MM-dd HH:mm:ss（null → null）。
 */
@Schema(name = "ThemeWebMenuItemUpdateRow")
public class ThemeWebMenuItemUpdateRowDoc {

	@Schema(description = "菜单项ID", example = "101")
	public Long id;

	@Schema(description = "所属菜单ID", example = "5")
	public Long menu_id;

	@Schema(description = "父菜单项ID（0=顶级）", example = "0")
	public Long parent_id;

	@Schema(description = "菜单项名称", example = "首页（改）")
	public String name;

	@Schema(description = "菜单项图片（可 null）", example = "https://example.com/menu/home.png")
	public String image_url;

	@Schema(description = "链接类型（缺省 url）", example = "url")
	public String link_type;

	@Schema(description = "关联目标值（可 null）", example = "/index")
	public String link_value;

	@Schema(description = "链接扩展信息（JSON 解码对象/数组；空白/非法/标量 → []）", example = "{}")
	public Object link_extra;

	@Schema(description = "排序", example = "1")
	public Integer sort;

	@Schema(description = "状态（1=启用 0=禁用）", example = "1")
	public Integer status;

	@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss，可 null）", example = "2026-12-04 10:00:00")
	public String created_at;

	@Schema(description = "更新时间（yyyy-MM-dd HH:mm:ss，本次更新时刻）", example = "2026-12-04 12:00:00")
	public String updated_at;
}
