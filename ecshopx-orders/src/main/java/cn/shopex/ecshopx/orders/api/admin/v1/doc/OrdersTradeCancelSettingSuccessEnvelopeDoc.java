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
 * 仅 OpenAPI 文档；取消订单配置成功信封（**标准 ApiResult**，TradeSettingController.getCancelSetting:104）。
 * data 恒含 repeat_cancel（Boolean；TradeCancelSettingRedisService.getCancelSetting:104-125 + ensureRepeatCancelNormalized:77-101）：
 * Redis key tradeCancelSetting:{sha1(companyId)}；缺失/空白/JSON 解析失败 → 缺省 false；
 * 存储值归一化：Boolean 原样 / Number intValue≠0 / String "true"(忽略大小写)・"1" → true，其余（含 Map/数组）→ false。
 * **写入路径（setCancelSetting）仅存 repeat_cancel 单键**，故常规数据恒 1 键；
 * Redis 值若被外部写入额外键会原样透传（动态键，无固定证据，不列入契约）。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.cancel.setting.get")。
 */
@Schema(name = "OrdersTradeCancelSettingSuccessEnvelope")
public class OrdersTradeCancelSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取消订单配置（恒含 repeat_cancel）")
	public OrdersTradeCancelSettingDataDoc data;

	@Schema(name = "OrdersTradeCancelSettingData")
	public static class OrdersTradeCancelSettingDataDoc {

		@Schema(description = "是否允许重复取消（Boolean；Redis 缺失/解析失败/非法类型 → false；Number≠0、\"true\"/\"1\" → true）",
				example = "false")
		public Boolean repeat_cancel;
	}
}