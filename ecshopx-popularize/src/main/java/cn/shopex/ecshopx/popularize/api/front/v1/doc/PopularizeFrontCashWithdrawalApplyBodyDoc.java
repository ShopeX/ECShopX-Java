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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金提现请求体（popularize front BrokerageController.applyCashWithdrawal，
 * {@code @FlexibleBody(required = false) Map}）。
 *
 * <p>证据：控制器 {@code merged = FlexibleHttpServletParameterMap.toObjectMap(request)} 后
 * {@code merged.putAll(body)} —— **同名 body 键覆盖 query**；非 JSON Content-Type 时
 * form-urlencoded / multipart 字段并入 query（required=false，空体/非法 JSON 回落 null）。
 *
 * <p>**只读 money 与 pay_type 两键**，其余键忽略。提现账号、姓名、手机号、小程序 appid
 * **一律取自 JWT claims**（{@code cashWithdrawalAuthClaimsView}：open_id 缺失回退 openid，
 * wxapp_appid 缺失回退 authorizer_appid → wxa_appid → ""），**不可由入参覆盖**。
 */
@Schema(
		name = "PopularizeFrontCashWithdrawalApplyBody",
		description = "佣金提现请求体（2 键；同名 body 覆盖 query；账号信息取自 JWT，不可入参覆盖）")
public class PopularizeFrontCashWithdrawalApplyBodyDoc {

	@Schema(
			description =
					"提现金额（**单位：分**，整数语义）。宽松解析为 double（null/空白/非数字/NaN/Inf → 0），"
							+ "服务再 (int) Math.floor 取整。校验顺序："
							+ "① <100 → 嵌入 422「佣金提现最少为1元」；"
							+ "② pay_type=wechat 且 >80000 → 嵌入 422「佣金单次最多提现800元」；"
							+ "③ 小于推广配置 limit_rebate×100（缺省/非法/≤0 时按 100 分）→ 嵌入 422「最少申请提现{元}元」",
			example = "1000")
	public Object money;

	@Schema(
			description =
					"提现支付类型（可选；null 或 trim 后空白 → wechat）。"
							+ "wechat：pay_account 取 claims.open_id、account_name 取 claims.username，且受 80000 分上限；"
							+ "alipay：取推广员表 alipay_account/alipay_name（任一为 null → 嵌入 422「请先设置提现支付宝账号」）；"
							+ "hfpay：额外要求已实名认证与已绑定提现银行卡（否则嵌入 422「请先完成实名认证」/「请绑定提现银行卡」）；"
							+ "其他取值原样落库并按 wechat 分支取账号（不受 80000 上限）",
			example = "wechat")
	public Object pay_type;
}