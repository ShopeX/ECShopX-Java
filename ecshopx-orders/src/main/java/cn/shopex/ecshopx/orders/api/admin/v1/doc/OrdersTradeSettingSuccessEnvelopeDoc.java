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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；交易配置成功信封（**标准 ApiResult**，TradeSettingController.getSetting:79）。
 * data 双形态（TradeBasicSettingRedisService.getSetting:65-97）：
 * Redis tradeBasicSetting:{sha1(companyId)} 缺失/空白 → **[]（空数组）**；
 * JSON 解析失败 → {is_open:false}；对象/空数组/null 根 → 存储键透传 + **is_open 归一化 Boolean**
 * （Boolean true 或字符串严格 "true" → true，其余 → false）；**非空数组/数字/字符串根 → IllegalStateException → 真实 500**。
 * 固定键仅 is_open（保存端 config 整体透传，可含其他键，无固定证据不列契约；
 * 前台消费方 WxappTradeSettingGetSettingService 亦仅读 is_open）。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.setting.get")。
 */
@Schema(name = "OrdersTradeSettingSuccessEnvelope")
public class OrdersTradeSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "交易配置：**对象（存储键透传 + is_open 布尔归一化）或 []（Redis 缺失/空白）**。"
			+ "解析失败 → 仅 {is_open:false}；非法根（非空数组/标量）→ 真实 500")
	public OrdersTradeSettingDataDoc data;

	@Schema(name = "OrdersTradeSettingData", description = "交易配置对象（恒含 is_open；其余键为保存端透传）")
	public static class OrdersTradeSettingDataDoc {

		@Schema(description = "是否开启（Boolean；Boolean true 或字符串严格 \"true\" → true，缺失/null/其余 → false）",
				example = "false")
		public Boolean is_open;
	}
}