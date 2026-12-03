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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；可见商户类型列表行（恒 10 键，扁平，**无 children/cur_level**）。
 * 证据：{@code MerchantTypeVisibleListQueryService.toApiRow}（:183-196，类型来自 {@code MerchantType} 域）
 * + mapRowsWithNames（:165-177）：name 经多语言解析（**语言硬编码 zh-CN**，译文非空取译文否则原名）。
 * 查询恒含 is_show=true 过滤；sort ASC + created ASC；sort 为 Long（null → 0，未做 int 转换）；is_show 输出 Integer 1/0。
 */
@Schema(name = "MerchantVisibleTypeListRow")
public class MerchantVisibleTypeListRowDoc {

	@Schema(description = "类型 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID（nullable）", example = "1")
	public Long company_id;

	@Schema(description = "类型名称（zh-CN 多语言译文非空时取译文，否则库内原名）", example = "示例类型")
	public String name;

	@Schema(description = "父级 ID（0 为顶级）", example = "0")
	public Long parent_id;

	@Schema(description = "路径（null → \"0\"）", example = "1")
	public String path;

	@Schema(description = "排序（Long；null → 0）", example = "0")
	public Long sort;

	@Schema(description = "层级（Integer；null → 1；顶级 1 / 二级 2）", example = "1")
	public Integer level;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1700000000")
	public Integer updated;

	@Schema(description = "是否显示（Integer 1/0；本列表恒 1——查询含 is_show=true 过滤）", example = "1")
	public Integer is_show;
}