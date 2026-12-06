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
 * 仅 OpenAPI 文档；H5 Js支付配置请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappOrderController.getJsPayConfig:296-320 —— 仅读取 url 一键（String.valueOf trim，缺失/null → 空串）。
 * company_id 取自 JWT claims（≤0 → 真实 401 固定文案）。
 */
@Schema(name = "OrdersFrontJsPayConfigBody", description = "Js支付配置入参（仅 url 键；query/body 等价合并，body 优先）")
public class OrdersFrontJsPayConfigBodyDoc {

	@Schema(
			description = "参与 JS-SDK 签名的当前页面 URL（可选；缺失/null → 空串；trim 后原样参与签名并回显 url；"
					+ "签名串 jsapi_ticket={ticket}&noncestr={nonceStr}&timestamp={timestamp}&url={url} SHA-1）",
			example = "https://m.example.com/order/pay?order_id=202612070001")
	public Object url;
}