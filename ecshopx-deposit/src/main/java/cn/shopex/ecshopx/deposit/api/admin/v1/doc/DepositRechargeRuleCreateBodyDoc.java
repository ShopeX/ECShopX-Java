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

package cn.shopex.ecshopx.deposit.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建充值面额规则请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code RechargeController.createRechargeRule} + {@code DepositAdminFlexibleInputMerge.merge}
 * （application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body）。
 * fixed_money 必填（元，BigDecimal ≤2 位小数 → 分；{@code RechargeRuleMergedFieldParser.parseFixedMoneyToFen}：
 * null/空白/非数值/超 2 位小数 → 嵌入 400 请填写正确的充值金额；分 <1 或 >10000000 → 同文案）；
 * rule_type 必填（枚举 gift/money/point；null/非法 → 嵌入 400 请选择正确的充值赠送类型）；
 * rule_data 可选（money/point → 非负整数字符串，非法 → 嵌入 400 请输入正确的赠送金额/积分；gift → 原样字符串）。
 * 面额重复 → 嵌入 400 当前面额数已存在，不能重复添加；公司 ≥14 个 → 嵌入 400 最多添加14个面额。
 */
@Schema(
		name = "DepositRechargeRuleCreateBody",
		description = "创建充值面额规则请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class DepositRechargeRuleCreateBodyDoc {

	@Schema(
			description = "充值面额（**必填，单位元**；≤2 位小数 → 分；null/空白/非数值/超 2 位小数/分 <1 或 >10000000 → 嵌入 400 请填写正确的充值金额）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "100")
	public Object fixed_money;

	@Schema(
			description = "充值赠送类型（**必填**；枚举 gift/money/point；null/非法 → 嵌入 400 请选择正确的充值赠送类型）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "money",
			allowableValues = {"gift", "money", "point"})
	public String rule_type;

	@Schema(
			description = "赠送数据（可选；money/point → 非负整数，非法 → 嵌入 400 请输入正确的赠送金额/积分；gift → 原样字符串；money/point null → \"0\"）",
			example = "10")
	public Object rule_data;
}