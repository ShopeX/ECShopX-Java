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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现设置保存请求字段（{@code @FlexibleBody(required=false) Map} +
 * 同名 query 覆盖合并）。证据：{@code AdapayWithdrawSetController.save mergeParam} +
 * {@code AdapayWithdrawSetSaveService.save} 读取的 5 键。
 */
@Schema(
		name = "AdapayWithdrawSetSaveBody",
		description =
			"提现设置字段（body 通道；同名 query isAuto/cash_amt/cash_type/distributor_id trim 非空白时覆盖 body）")
public class AdapayWithdrawSetSaveBodyDoc {

	@Schema(
			description =
					"是否自动提现；必填 true/false（布尔或字符串，忽略大小写；缺失/其他值报「是否开启自动提现」）；"
							+ "true 时 rule.type、cash_amt、cash_type 必填",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "true")
	public Object isAuto;

	@Schema(
			description =
					"提现金额（元）；isAuto=true 必填（缺失/非法「店铺账号提现金额」）；≥0 且 ×100 须为整数分"
							+ "（否则「店铺账号提现金额必须是大于等于0的整数」）；isAuto=false 且缺省时沿用旧值/0",
			example = "1.00")
	public Object cash_amt;

	@Schema(
			description =
					"提现类型（T0/T1/D1，见获取接口 cash_types）；isAuto=true 必填非空白（否则「提现类型」）；"
							+ "false 且缺省沿用旧值/空串",
			example = "T1")
	public String cash_type;

	@Schema(
			description =
					"目标店铺 id；可选；缺省/非正数回退 JWT distributor_id；非数字字符串报「请选择店铺」；"
							+ "非 admin 且 JWT 有店铺范围时越权报 403「店铺权限不足」；店铺查无同报 403",
			example = "1")
	public Object distributor_id;

	@Schema(
			description =
					"自动提现规则对象；isAuto=true 时 type 必填非空白（否则「规则类型必填」）；"
							+ "固定键 type（如 month）与 filter（如 {day:\"1\"}，序列化测试向量）；"
							+ "非对象视为 {}；整体 PHP serialize 后落库",
			example = "{\"type\":\"month\",\"filter\":{\"day\":\"1\"}}")
	public Object rule;
}