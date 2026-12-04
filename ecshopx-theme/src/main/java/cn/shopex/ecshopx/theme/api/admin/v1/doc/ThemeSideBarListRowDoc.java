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
 * 仅 OpenAPI 文档；侧边栏列表行（toRowMap 恒 8 键；**无 setting**——select 未取；disabled 输出 0/1 整数）。
 * pages：空白 → ""（空串）；非空白去首尾逗号后 split(",",-1) 字符串数组（保留空元素）。
 */
@Schema(name = "ThemeSideBarListRow")
public class ThemeSideBarListRowDoc {

	@Schema(description = "侧边栏ID", example = "12")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域ID（原样，可 null）", example = "0")
	public Long regionauth_id;

	@Schema(description = "名称", example = "首页侧边栏")
	public String name;

	@Schema(description = "关联页面（空白 → 空串；否则去首尾逗号拆数组，保留空元素）", example = "[\"index\",\"goods_detail\"]")
	public Object pages;

	@Schema(description = "是否禁用（0/1 整数；null/false → 0）", example = "0")
	public Integer disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764979200")
	public Integer updated;
}
