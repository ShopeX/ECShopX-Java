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
 * 仅 OpenAPI 文档；创建定向促销请求体（@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。语言取 **country_code 请求头**（下划线转横线；非法回退 zh-CN），非 body 键。
 * **id 非空且非 0 时本 POST 也走更新分支**（与 PUT /discount 共用逻辑但校验不同——PUT 另有元→分与后置校验）。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountCreateBody")
public class PromotionsSpecificCrowdDiscountCreateBodyDoc {

	@Schema(description = "针对人群 ID（**必填正整数**；缺失/空白/非数字/≤0 → 422「请选择针对人群」；"
			+ "specific_type=member_tag 时校验 member_tags（company+tag_id）存在，查无 → 422「请选择正确的针对人群」硬编码）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object specific_id;

	@Schema(description = "人群类型（可选；空白/null → member_tag；**仅 member_tag 校验存在性，其他值原样落库不校验**）",
			example = "member_tag")
	public String specific_type;

	@Schema(description = "周期类型（可选整数，缺省 1；非数字 → 422「周期类型参数格式不正确」；**=2（指定周期）时 start_time 必填非 0**，"
			+ "否则 422「指定周期时，开始时间和结束时间必填」（**实现仅检查 start_time**）；其他值不校验范围）",
			example = "1")
	public Object cycle_type;

	@Schema(description = "开始时间（可选；Unix 秒/毫秒（BigDecimal 整数位数 >10 → ÷1000）；空白忽略；非法 → 422「时间戳格式不正确」；cycle_type=2 必填非 0）",
			example = "1765332000")
	public Object start_time;

	@Schema(description = "结束时间（可选；归一化同 start_time；无与 start 的先后校验）", example = "1765418400")
	public Object end_time;

	@Schema(description = "折扣（**必填 1-100 整数**（百分比）；缺失/空白/非整数 → 422「折扣参数格式不正确」；越界 → 422「周期内优惠折扣必须1-100的整数」）",
			example = "90", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object discount;

	@Schema(description = "周期内优惠限额（元，**必填数字**；缺失/空白 → 422「周期内优惠限额必须为数字」；非法 → 422「周期内优惠限额格式不正确」；"
			+ "×100 DOWN 存分；分值 > Integer.MAX_VALUE → 422「优惠限额超出最大值」；可为负（无下界校验））",
			example = "100.00", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object limit_total_money;

	@Schema(description = "状态（可选长整数；缺省/空白 → 1；非数字 → 422「状态参数格式不正确」硬编码；无范围校验）", example = "1")
	public Object status;

	@Schema(description = "记录 ID（可选；**非空且非 0 → 本 POST 转更新分支**：非数字 → 422「记录ID格式不正确」硬编码；"
			+ "id+company 查无 → 422「未查询到更新数据」；命中则按传键覆盖更新并返回更新行）", example = "0")
	public Object id;
}
