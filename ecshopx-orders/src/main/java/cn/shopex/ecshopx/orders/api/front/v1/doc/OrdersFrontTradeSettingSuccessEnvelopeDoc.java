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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 交易配置成功信封（标准 ApiResult，front TradeSettingController.getSetting）。
 * 证据：WxappTradeSettingGetSettingService.getSetting ——
 * **data 双形态**：
 * 1) tradeBasicSetting Redis 为对象 → 存储键透传 + **is_open 布尔归一化**（字符串严格 "true" → true）
 *    + **is_recharge_status 布尔**（recharge 配置 recharge_status，Boolean.parseBoolean；恒追加）；
 *    固定键仅 is_open/is_recharge_status（其余键保存端透传，无固定证据不列契约；解析失败 → {is_open:false,is_recharge_status:…}）；
 * 2) Redis 缺失/空白（List 形态）→ **仅 {is_recharge_status}**（is_open 省略，见 RechargeOnly 信封）。
 * 非空数组/标量根 → IllegalStateException → 真实 500。
 * 副作用：无（只读 Redis）。
 */
@Schema(name = "OrdersFrontTradeSettingSuccessEnvelope")
public class OrdersFrontTradeSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "交易配置对象（is_open 归一化 + is_recharge_status 恒追加；其余键保存端透传）")
	public OrdersFrontTradeSettingDataDoc data;

	@Schema(name = "OrdersFrontTradeSettingData", description = "交易配置对象（恒含 is_open/is_recharge_status；其余键透传）")
	public static class OrdersFrontTradeSettingDataDoc {

		@Schema(description = "是否开启交易（Boolean；字符串严格 \"true\" → true，缺失/其余 → false）", example = "true")
		public Boolean is_open;

		@Schema(description = "是否开启充值（Boolean；recharge_status Boolean.parseBoolean，缺失/非法 → false）", example = "false")
		public Boolean is_recharge_status;
	}

	/** Redis 缺失形态：仅 is_recharge_status。 */
	@Schema(name = "OrdersFrontTradeSettingRechargeOnlyEnvelope", description = "交易配置缺失形态信封（Redis 缺失/空白，data 仅 {is_recharge_status}）")
	public static class OrdersFrontTradeSettingRechargeOnlyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "仅充值开关（is_open 省略）")
		public OrdersFrontTradeSettingRechargeOnlyDataDoc data;
	}

	@Schema(name = "OrdersFrontTradeSettingRechargeOnlyData")
	public static class OrdersFrontTradeSettingRechargeOnlyDataDoc {

		@Schema(description = "是否开启充值（Boolean）", example = "false")
		public Boolean is_recharge_status;
	}
}