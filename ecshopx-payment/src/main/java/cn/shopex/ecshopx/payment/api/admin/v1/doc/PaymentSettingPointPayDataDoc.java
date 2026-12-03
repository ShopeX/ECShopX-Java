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


package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付配置 point_pay 分支 data（PaymentSettingReadService:93-95 →
 * PointMemberRuleReadService.getPointRule:55-90）。恒 12 键缺省模板 + Redis 规则 putAll 覆盖（可含额外键，不列契约）
 * + name 语言覆盖（country_code 切片）。**本分支恒对象，无 [] 形态**。
 */
@Schema(name = "PaymentSettingPointPayData")
public class PaymentSettingPointPayDataDoc {

	@Schema(description = "是否开启会员积分（缺省 false；Redis 覆盖）", example = "false")
	public Object isOpenMemberPoint;

	@Schema(description = "获得积分比例（缺省 1）", example = "1")
	public Object gain_point;

	@Schema(description = "积分上限（缺省 9999999）", example = "9999999")
	public Object gain_limit;

	@Schema(description = "积分有效天数（缺省 7）", example = "7")
	public Object gain_time;

	@Schema(description = "是否开启积分抵扣（缺省 false）", example = "false")
	public Object isOpenDeductPoint;

	@Schema(description = "抵扣比例上限（缺省 100）", example = "100")
	public Object deduct_proportion_limit;

	@Schema(description = "抵扣积分数（缺省 0）", example = "0")
	public Object deduct_point;

	@Schema(description = "积分获取场景（缺省 order）", example = "order")
	public Object access;

	@Schema(description = "规则描述（缺省空串）", example = "")
	public Object rule_desc;

	@Schema(description = "积分优先支付（缺省 0）", example = "0")
	public Object point_pay_first;

	@Schema(description = "可抵运费（缺省 1）", example = "1")
	public Object can_deduct_freight;

	@Schema(description = "积分名称（缺省「积分」；语言覆盖键存在时覆写；Redis 规则可覆盖）", example = "积分")
	public Object name;

}
