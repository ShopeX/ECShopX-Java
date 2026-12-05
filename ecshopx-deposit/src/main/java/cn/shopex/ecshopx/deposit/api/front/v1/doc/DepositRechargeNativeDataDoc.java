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
 * 仅 OpenAPI 文档；微信扫码（wxpaypc→NATIVE）成功 data（2 键，unify:202-205）。
 */
@Schema(name = "DepositRechargeNativeData")
public class DepositRechargeNativeDataDoc {

	@Schema(description = "微信 Native 二维码链接", example = "weixin://wxpay/bizpayurl?pr=abc")
	public String code_url;

	@Schema(description = "流水标识")
	public DepositRechargeTradeInfoDoc trade_info;
}
