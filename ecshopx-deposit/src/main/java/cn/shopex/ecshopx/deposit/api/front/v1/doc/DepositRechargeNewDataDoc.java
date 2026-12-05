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
 * 仅 OpenAPI 文档；预存款充值（新）成功 data（恒 3 键，rechargeNew:290-294）。order_id=生成的储值流水号（落库 NOTPAY）；pay_type=入参原始值回显（缺键 wxpayh5/可为 null/任意 JSON 类型）；order_type 恒 recharge。**不调用微信下单**。
 */
@Schema(name = "DepositRechargeNewData")
public class DepositRechargeNewDataDoc {

	@Schema(description = "储值流水号", example = "CZ123")
	public String order_id;

	@Schema(description = "支付方式原样回显（缺键 wxpayh5；可为 null/数字等任意 JSON 类型）", example = "wxpayh5")
	public Object pay_type;

	@Schema(description = "订单类型，恒 recharge", example = "recharge")
	public String order_type;
}
