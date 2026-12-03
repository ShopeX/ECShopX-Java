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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；物品行（恒 10 键）。
 * 证据：{@code ThingsRowMapSupport.toThingRowMap}（:28-41，类型来自 {@code Things} 域，表 onecode_things）。
 * **price 单位为分**（官方建议售价，Integer）；batch_total_count/batch_total_quantity null → 0；
 * 列表查询：company_id 过滤 + thing_name **精确匹配**（键存在且 trim 非空时 eq，非 LIKE）；created DESC。
 */
@Schema(name = "OneCodeThingsListRow")
public class OneCodeThingsListRowDoc {

	@Schema(description = "物品 ID", example = "1")
	public Long thing_id;

	@Schema(description = "物品名称", example = "示例物品")
	public String thing_name;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "官方建议售价（Integer，**单位：分**）", example = "9900")
	public Integer price;

	@Schema(description = "图片 URL", example = "https://example.com/thing.jpg")
	public String pic;

	@Schema(description = "图文详情（nullable）", example = "")
	public String intro;

	@Schema(description = "总批次数（Integer；null → 0）", example = "1")
	public Integer batch_total_count;

	@Schema(description = "总件数（Integer；null → 0）", example = "100")
	public Integer batch_total_quantity;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；nullable）", example = "1700000000")
	public Integer updated;
}