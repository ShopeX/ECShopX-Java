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
 * 仅 OpenAPI 文档；定向促销列表行（toColumnMap 12 键 − limit_total_money 移末尾 + specific_name/start_date/end_date，恒 15 键）。
 * **limit_total_money 元两位小数字符串（分 ÷100 scale 2 DOWN；null → null）——与详情整数字符串不同**；
 * specific_name 查无 → 空串（详情为 null）；start_date/end_date yyyy-MM-dd 系统时区，**时间 null → Epoch 日期文本（如 1970-01-01），非 null**。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountListRow")
public class PromotionsSpecificCrowdDiscountListRowDoc {

	@Schema(description = "记录 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "人群类型", example = "member_tag")
	public String specific_type;

	@Schema(description = "针对人群 ID", example = "5")
	public Long specific_id;

	@Schema(description = "周期类型", example = "2")
	public Integer cycle_type;

	@Schema(description = "开始时间（Unix 秒，可 null）", example = "1765332000")
	public Long start_time;

	@Schema(description = "结束时间（Unix 秒，可 null）", example = "1765418400")
	public Long end_time;

	@Schema(description = "折扣（1-100 百分比整数）", example = "90")
	public Long discount;

	@Schema(description = "状态", example = "1")
	public Long status;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;

	@Schema(description = "人群名称（member_tags.tag_name；**查无 → 空串**；tag_name null 也归一为空串）", example = "高价值会员")
	public String specific_name;

	@Schema(description = "开始日期文本（yyyy-MM-dd 系统时区；**start_time null → Epoch 日期（1970-01-01）**）", example = "2026-12-10")
	public String start_date;

	@Schema(description = "结束日期文本（同上；null → Epoch 日期）", example = "2026-12-11")
	public String end_date;

	@Schema(description = "周期内优惠限额（**元两位小数字符串**，分 ÷100 scale 2 DOWN；null → null）", example = "100.00")
	public String limit_total_money;
}
