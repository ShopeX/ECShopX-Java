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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户积分规则设置请求体（PointMemberRuleController.save:92-97）。
 * 双通道：**Content-Type 含 application/json → merged=query+body（body 覆盖）**；否则仅 body（query 忽略）。
 * 消费键（PointMemberRuleSaveService.saveFromAdminRequest:57-98 + validate:142-206）：
 * country_code（缺省 zh-CN，语言键后缀）；name（≤8 字符否则 422「积分名最长为8个字符」；非空白另写语言覆盖键）；
 * isOpenMemberPoint/isOpenDeductPoint（trim 后须 "true"/"false" 否则 422；**开积分时 gain_point≥0/gain_limit≥1/gain_time≥0 必填**；
 * **开抵扣时 deduct_proportion_limit≥1/deduct_point≥0 必填**）；
 * deduct_proportion_limit（**非 false/空/"0" 的 isOpenDeductPoint 触发 1-100 正整数格式校验**，违规 422「每单积分抵扣金额上限为1-100的整数」）；
 * access="order" 时 include_freight 必填非空白（否则 422「是否包含运费错误」）。
 * **其余键 putAll 透传合并进 Redis 规则**（含 gain_point/gain_limit/gain_time/deduct_point/point_pay_first/can_deduct_freight/rule_desc 等）。
 * 布尔 toggle（isOpenMemberPoint/isOpenDeductPoint/include_freight）写 Redis 前归一字符串 "true"/"false"。
 */
@Schema(name = "PointMemberRuleSaveBody")
public class PointMemberRuleSaveBodyDoc {

	@Schema(description = "语言（可选；缺省 zh-CN；name 语言覆盖键后缀）", example = "zh-CN")
	public Object country_code;

	@Schema(description = "积分名称（可选；trim 后 ≤8 字符否则嵌入 422「积分名最长为8个字符」；非空白另写语言覆盖键）", example = "积分")
	public Object name;

	@Schema(description = "是否开启会员积分（可选；trim 后须 \"true\"/\"false\" 否则 422「是否开启积分错误」；true 时 gain_point/gain_limit/gain_time 必填）",
			example = "true")
	public Object isOpenMemberPoint;

	@Schema(description = "是否开启积分抵扣（可选；trim 后须 \"true\"/\"false\" 否则 422「是否开启积分抵扣错误」；true 时 deduct_proportion_limit/deduct_point 必填；"
			+ "**非 false/空/\"0\" 值触发上限 1-100 正整数校验**）", example = "true")
	public Object isOpenDeductPoint;

	@Schema(description = "获取积分比例（开积分时必填；BigDecimal ≥0，违规 422「获取积分比例必填」）", example = "1")
	public Object gain_point;

	@Schema(description = "获取积分限制（开积分时必填；≥1，违规 422「获取积分限制必填」）", example = "9999999")
	public Object gain_limit;

	@Schema(description = "获取积分时间点（开积分时必填；≥0，违规 422「获取积分时间点必填」）", example = "7")
	public Object gain_time;

	@Schema(description = "每单积分抵扣金额上限（开抵扣时必填 ≥1「每单积分抵扣金额上限最小为1」；另受 1-100 正整数格式校验）", example = "100")
	public Object deduct_proportion_limit;

	@Schema(description = "抵扣积分比例（开抵扣时必填；≥0，违规 422「抵扣积分比例必填」）", example = "10")
	public Object deduct_point;

	@Schema(description = "积分获取场景（\"order\" 时 include_freight 必填非空白）", example = "order")
	public Object access;

	@Schema(description = "是否包含运费（access=order 时必填非空白，否则 422「是否包含运费错误」；布尔写 Redis 归一字符串）", example = "true")
	public Object include_freight;

	@Schema(description = "积分优先支付（可选透传合并）", example = "0")
	public Object point_pay_first;

	@Schema(description = "可抵运费（可选透传合并）", example = "1")
	public Object can_deduct_freight;

	@Schema(description = "规则描述（可选透传合并）", example = "")
	public Object rule_desc;
}