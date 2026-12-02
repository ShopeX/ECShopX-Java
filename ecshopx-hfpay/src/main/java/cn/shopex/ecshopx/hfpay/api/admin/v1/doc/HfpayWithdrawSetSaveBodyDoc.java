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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；汇付提现设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code HfpayWithdrawSetController.save}：{@code HfpayHfFileRequestMergeService.merge}
 * （query/form 每键首值 + JSON body 非 null 键覆盖）；company_id 强制取 JWT（Number 且 >0，否则真实 401 包装 401001）。
 * {@code HfpayWithdrawSetSaveService.save}：withdraw_method 必填（缺失/空白 → 包装 422「请选择提现方式」；
 * Number intValue/数字串解析，须 ≥0，负数/非数字 → 同文案）；
 * distributor_money 必填（缺失/空白 → 包装 422「店铺账号提现金额必填」；元数值，正则校验非负数（可小数），
 * ×100 转分须精确（超两位小数 → 包装 422「店铺账号提现金额必须是大于等于0的整数」）；
 * >100000000 分（100 万元）→ 包装 422「店铺账号提现金额不能超过100万元」）。
 * 已有行（company_id LIMIT 1）→ 更新 withdraw_method/distributor_money（分字符串）/updated_at；无行 → insert。其余键不读取。
 */
@Schema(
		name = "HfpayWithdrawSetSaveBody",
		description = "汇付提现设置入参（withdraw_method/distributor_money 必填；query/form 与 JSON body 合并，body 覆盖）")
public class HfpayWithdrawSetSaveBodyDoc {

	@Schema(
			description = "提现方式（必填；非负整数，数字/数字串；缺失/空白/负数/非数字 → 包装 422「请选择提现方式」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object withdraw_method;

	@Schema(
			description =
					"店铺账号提现金额（必填；**元**数值，非负（可小数，转分须精确即最多两位小数）；缺失/空白 → 包装 422「店铺账号提现金额必填」；"
							+ "负数/格式非法/超两位小数 → 包装 422「店铺账号提现金额必须是大于等于0的整数」；>100 万元 → 包装 422「店铺账号提现金额不能超过100万元」；存储为分字符串）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "100.00")
	public Object distributor_money;
}