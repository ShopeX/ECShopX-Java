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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建定向促销返回行（toColumnMap，恒 12 键；更新分支同形态）。类型证据 SpecificCrowdDiscount 域。
 * limit_total_money 为**分**（Integer）；start_time/end_time 秒（可 null）；新建 updated=null、更新分支 created 沿用库内。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountCreateRow")
public class PromotionsSpecificCrowdDiscountCreateRowDoc {

	@Schema(description = "记录 ID（insert 回填）", example = "1")
	public Long id;

	@Schema(description = "公司 ID（JWT）", example = "1")
	public Long company_id;

	@Schema(description = "人群类型（member_tag 或原样传值）", example = "member_tag")
	public String specific_type;

	@Schema(description = "针对人群 ID", example = "5")
	public Long specific_id;

	@Schema(description = "周期类型（1 缺省 / 2 指定周期 / 其他原样）", example = "1")
	public Integer cycle_type;

	@Schema(description = "开始时间（Unix 秒；未传 → null）", example = "1765332000")
	public Long start_time;

	@Schema(description = "结束时间（Unix 秒；未传 → null）", example = "1765418400")
	public Long end_time;

	@Schema(description = "折扣（1-100 百分比整数）", example = "90")
	public Long discount;

	@Schema(description = "周期内优惠限额（**分**，元 ×100 DOWN）", example = "10000")
	public Integer limit_total_money;

	@Schema(description = "状态（缺省 1）", example = "1")
	public Long status;

	@Schema(description = "创建时间（Unix 秒；新建 now，更新分支沿用）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；**新建 null**，更新分支 now）", example = "null")
	public Integer updated;
}
