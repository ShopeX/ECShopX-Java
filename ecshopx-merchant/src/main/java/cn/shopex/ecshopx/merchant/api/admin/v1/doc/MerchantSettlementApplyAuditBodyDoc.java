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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；审核商户入驻申请请求体（{@code MerchantSettlementApplyController.collectAuditParams:400-431}，仅读 4 键）。
 * 双通道：query/form 参数（同名 key 或 key[] 别名；单值标量、多值列表取首）与 application/json body 同名键等价，**JSON body 逐键覆盖**。
 * **JSON 解析失败/非对象 → IOException 未捕获 → 真实 500**（不同于其它端点的 422 包装）。
 * 校验（{@code MerchantSettlementApplyAuditParamValidator.validate:27-64}）：
 * id 必填（null/空白 → 422「申请ID必填」；非正整数 → 422「申请ID无效」）；
 * audit_status 必填（null/空白 → 422「审核状态必填」；仅 2/3〔字符串或数字〕→ 否则 422「审核状态无效」）；
 * audit_goods 必填（null/空白 → 422「审核商品必填」；布尔/0/1/"true"/"false"〔大小写不敏感〕→ 否则 422「审核商品无效」）；
 * audit_memo 可选（非空字符串超 300 码点 → 422「审核备注不能超过300个字符」；显式 null 写库 null）。
 */
@Schema(name = "MerchantSettlementApplyAuditBody")
public class MerchantSettlementApplyAuditBodyDoc {

	@Schema(
			description = "入驻申请 ID（**必填**；正整数或数字字符串；null/空白 → 422「申请ID必填」；非正整数 → 422「申请ID无效」）",
			example = "1")
	public Object id;

	@Schema(
			description =
					"审核结果（**必填**）：2 审核成功 / 3 审核驳回（字符串或数字；null/空白 → 422「审核状态必填」；其他值 → 422「审核状态无效」）",
			example = "2")
	public Object audit_status;

	@Schema(
			description =
					"是否平台审核商品（**必填**）：布尔 true/false、数字 0/1 或字符串 \"1\"/\"0\"/\"true\"/\"false\"（大小写不敏感）；"
							+ "null/空白 → 422「审核商品必填」；其他值 → 422「审核商品无效」",
			example = "true")
	public Object audit_goods;

	@Schema(
			description =
					"审核备注（可选；非空字符串 ≤300 码点，超长 → 422「审核备注不能超过300个字符」；键存在且 null → 写库 null；键缺失不更新该列）",
			example = "资料齐全，审核通过")
	public Object audit_memo;
}