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
 * 仅 OpenAPI 文档；充值流水标识（order_id/trade_id 同值 = 生成的储值流水号 deposit_trade_id，落库 trade_status=NOTPAY）。
 */
@Schema(name = "DepositRechargeTradeInfo")
public class DepositRechargeTradeInfoDoc {

	@Schema(description = "储值流水号（DepositTradeIdGenerator 生成）", example = "CZ123")
	public String order_id;

	@Schema(description = "同 order_id", example = "CZ123")
	public String trade_id;
}
