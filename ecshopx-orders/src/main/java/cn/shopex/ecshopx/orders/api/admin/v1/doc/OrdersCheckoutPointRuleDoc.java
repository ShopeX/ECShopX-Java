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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；结算积分规则（point_rule，恒 14 键）。
 * 证据：ShopadminNormalOrderTempInfoEnrichmentService.normalizePointRuleForCheckout:497-522；
 * 源 PointMemberRuleReadService.getPointRule(companyId)；布尔归一 phpStringBool → "true"/"false" 字符串。
 */
@Schema(name = "OrdersCheckoutPointRule")
public class OrdersCheckoutPointRuleDoc {

	@Schema(description = "积分名称", example = "积分")
	public String name;

	@Schema(description = "是否开启会员积分（\"true\"/\"false\"）", example = "true")
	public String isOpenMemberPoint;

	@Schema(description = "获取积分比例", example = "1")
	public String gain_point;

	@Schema(description = "获取积分限制", example = "1")
	public String gain_limit;

	@Schema(description = "获取积分时间点", example = "0")
	public String gain_time;

	@Schema(description = "是否开启积分抵扣（\"true\"/\"false\"）", example = "true")
	public String isOpenDeductPoint;

	@Schema(description = "每单积分抵扣金额上限比例", example = "100")
	public String deduct_proportion_limit;

	@Schema(description = "抵扣积分比例", example = "100")
	public String deduct_point;

	@Schema(description = "抵扣门槛（order 等）", example = "order")
	public String access;

	@Schema(description = "规则描述", example = "")
	public String rule_desc;

	@Schema(description = "积分优先支付", example = "0")
	public String point_pay_first;

	@Schema(description = "是否可抵扣运费", example = "0")
	public String can_deduct_freight;

	@Schema(description = "是否包含运费（\"true\"/\"false\"；缺省 \"true\"）", example = "true")
	public String include_freight;

	@Schema(description = "推广佣金类型（缺省 money）", example = "money")
	public String popularize_commission_type;
}