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
 * 仅 OpenAPI 文档；交易配置保存请求体（TradeSettingController.setSetting，merged=query/form+body，body 覆盖）。
 * 仅读 1 键 config（**整体透传** objectMapper.writeValueAsString 后写 Redis tradeBasicSetting:{sha1(companyId)}，
 * 无键级校验；缺失 → 存 JSON null）。config 内固定消费键 is_open（GET 侧归一化：Boolean true 或字符串严格 "true" → true）。
 * **注意**：config 若存为非空数组/数字/字符串根，GET 读取时抛 IllegalStateException → 真实 500；建议对象。
 */
@Schema(name = "OrdersTradeSettingSaveBody")
public class OrdersTradeSettingSaveBodyDoc {

	@Schema(description = "交易配置（可选；整体 JSON 序列化透传存储，无键级校验；缺失 → 存 null。"
			+ "固定消费键 is_open：Boolean true 或字符串 \"true\" → 开启；建议对象根，非空数组/标量根会使 GET 读取 500）",
			example = "{\"is_open\":true}")
	public Object config;
}