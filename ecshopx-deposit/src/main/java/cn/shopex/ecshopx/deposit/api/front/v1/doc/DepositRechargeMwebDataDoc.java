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
 * 仅 OpenAPI 文档；微信 H5（wxpayh5→MWEB）成功 data（2 键，unify:191-194）。
 */
@Schema(name = "DepositRechargeMwebData")
public class DepositRechargeMwebDataDoc {

	@Schema(description = "微信 H5 支付跳转链接", example = "https://wx.tenpay.com/cgi-bin/mweb?t=1")
	public String mweb_url;

	@Schema(description = "流水标识")
	public DepositRechargeTradeInfoDoc trade_info;
}
