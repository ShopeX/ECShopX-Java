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
 * 仅 OpenAPI 文档；用户积分规则详情 data（PointMemberRuleController.info:69-88）。
 * 基础 12 键缺省模板 + Redis memeberpoint:rule:{companyId} putAll 覆盖（可含额外键，不列契约）
 * + name 语言覆盖（PointMemberRuleReadService.getPointRule:55-90）
 * + 控制器兜底 access（null → order）/include_freight（null → 字符串 "true"）
 * + **恒追加 popularize_commission_type**（PopularizeCommissionTypeReadService:46-73，money/point 枚举，缺省 money）
 * = 14 键上限。**恒对象，无 [] 形态**。
 */
@Schema(name = "PointMemberRuleData", description = "积分规则（14 键上限）")
public class PointMemberRuleDataDoc {

	@Schema(description = "是否开启会员积分（缺省 false；Redis 规则覆盖，类型原样）", example = "false")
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

	@Schema(description = "积分获取场景（模板缺省 order；**控制器 null 兜底 order**）", example = "order")
	public Object access;

	@Schema(description = "规则描述（缺省空串）", example = "")
	public Object rule_desc;

	@Schema(description = "积分优先支付（缺省 0）", example = "0")
	public Object point_pay_first;

	@Schema(description = "可抵运费（缺省 1）", example = "1")
	public Object can_deduct_freight;

	@Schema(description = "积分名称（缺省「积分」；country_code 语言覆盖键存在时覆写）", example = "积分")
	public Object name;

	@Schema(description = "含运费（**控制器 null 兜底字符串 \"true\"**；Redis 规则可带本键）", example = "true")
	public Object include_freight;

	@Schema(description = "推广佣金类型（**控制器恒追加**；Redis commission_type ∈ money/point 才透传，缺失/非法 → money）", example = "money")
	public String popularize_commission_type;

}
