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
 * 仅 OpenAPI 文档；H5 支付结果查询请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappPaymentController.query —— 仅读取 trade_id 一键：
 * 键存在且宽松 falsy（null/false/0/空白/\"0\"/空集合/空 Map）→ **嵌入 400** 支付单不存在；
 * 键缺失 → tradeId=null → 服务层同文案 400；数字 → Long.toString，其余 trim 字符串。
 */
@Schema(name = "OrdersFrontPaymentQueryBody", description = "支付结果查询入参（仅 trade_id 键，必填；query/body 等价合并，body 优先）")
public class OrdersFrontPaymentQueryBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "支付单号（**必填**；缺失/falsy → 嵌入 400 支付单不存在；trade 表查无 → 400 支付单不存在）",
			example = "202612070001T1")
	public Object trade_id;
}