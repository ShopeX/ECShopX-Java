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
 * 仅 OpenAPI 文档；保存分账配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code HfpayLedgerConfigController.save}：{@code HfpayHfFileRequestMergeService.merge}
 * （query/form 每键首值 + JSON body 非 null 键覆盖）；company_id 强制取 JWT（Number 且 >0，否则真实 401 包装 401001）。
 * {@code HfpayLedgerConfigSaveService.save}：rate 必填（缺失/空白/非数字 → 包装 422「费率必填」；×100 HALF_UP 取整存储；
 * >3000 → 包装 422「服务费率不得超过30」）；business_type 必填 1/2（其他/缺失 → 包装 422「不支持的业务模式」）；
 * business_type=2 时 agent_number/provider_number/app_id 必填（「XX必填」/「XX不能为空」）；
 * 已有行自动注入 hfpay_ledger_config_id 走更新（客户端传入非空值亦强制更新；非数字 → 包装 422「参数格式错误: hfpay_ledger_config_id」；
 * 行不存在 → 包装 422「未查询到更新数据」）；无行 → insert。is_open 键存在且非 null 时 trim 字符串写入。其余键不读取。
 */
@Schema(
		name = "HfpayLedgerConfigSaveBody",
		description = "保存分账配置入参（rate/business_type 必填；business_type=2 时三渠道键必填；query/form 与 JSON body 合并，body 覆盖）")
public class HfpayLedgerConfigSaveBodyDoc {

	@Schema(
			description = "平台服务费率（必填；百分比数值，×100 HALF_UP 取整存储；缺失/空白/非数字 → 包装 422「费率必填」；存储值 >3000（即 >30%）→ 包装 422「服务费率不得超过30」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "10")
	public Object rate;

	@Schema(
			description = "业务模式（必填；1/2，数字或数字串；null/空白/其他 → 包装 422「不支持的业务模式」；2 → 代理商/服务商/小程序三键必填）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object business_type;

	@Schema(description = "分账开关（可选；键存在且非 null 时 String.valueOf trim 写入，如 \"true\"/\"false\"）", example = "true")
	public Object is_open;

	@Schema(description = "代理商商户号（business_type=2 必填 → 包装 422「代理商商户号必填」/「代理商商户号不能为空」；其他模式可选，trim 写入，null → \"\"）")
	public String agent_number;

	@Schema(description = "服务商渠道号（business_type=2 必填 → 包装 422「服务商渠道号必填」/「服务商渠道号不能为空」；其他模式可选，trim 写入，null → \"\"）")
	public String provider_number;

	@Schema(description = "小程序 appID（business_type=2 必填 → 包装 422「小程序appID必填」/「小程序appid不能为空」；其他模式可选，trim 写入，null → \"\"）")
	public String app_id;

	@Schema(
			description = "分账配置 ID（可选；已有行自动注入；客户端传入非空值 → 强制更新路径；非数字 → 包装 422「参数格式错误: hfpay_ledger_config_id」；行不存在 → 包装 422「未查询到更新数据」）",
			nullable = true)
	public Object hfpay_ledger_config_id;
}