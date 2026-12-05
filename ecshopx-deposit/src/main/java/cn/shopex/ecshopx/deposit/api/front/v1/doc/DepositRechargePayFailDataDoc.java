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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信支付/授权失败 data（HTTP 200 嵌入 400，BadRequestException → DINGO_400，无 code 键）。文案：请在支付宝小程序授权登录（alipaymini 无 claims.alipay_user_id）/ 不支持支付服务，请联系商家（Redis wxpay 配置五凭证缺失或 appid 无法解析）/ 支付失败（响应空/缺 mweb_url/code_url/prepay_id）/ **微信 err_code_des 或 return_msg 原文动态透传**（unify:174-179）。
 */
@Schema(name = "DepositRechargePayFailData")
public class DepositRechargePayFailDataDoc {

	@Schema(description = "错误文案（三种固定 + 微信侧动态原文）", example = "不支持支付服务，请联系商家")
	public String message;

	@Schema(description = "嵌入状态码，固定 400", example = "400")
	public Integer status_code;
}
