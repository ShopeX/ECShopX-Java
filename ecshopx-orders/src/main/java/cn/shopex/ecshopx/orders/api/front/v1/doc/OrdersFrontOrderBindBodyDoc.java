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
 * 仅 OpenAPI 文档；H5 绑定订单请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappOrderController.bindUserOrder —— 仅读取 auth_code 一键（body/query 等价）；
 * company_id/user_id 取自 JWT claims（company≤0 → 真实 401；user_id≤0 → 嵌入 422 还未授权，请授权手机号！）。
 * auth_code **必填**（空白/"0" → 嵌入 400 小票验证码必填）；与订单 bind_auth_code 精确匹配。
 * 副作用（@Transactional）：normal_orders/order_associations/normal_orders_items/trade 四表 user_id/mobile 回写 +
 * 售后单绑定 + 新客标签 reconcile。
 */
@Schema(name = "OrdersFrontOrderBindBody", description = "绑定订单入参（query/body 等价合并，body 优先；仅 auth_code 键）")
public class OrdersFrontOrderBindBodyDoc {

	@Schema(description = "小票验证码（**必填**；空白/\"0\" → 嵌入 400 小票验证码必填；与订单 bind_auth_code 精确匹配，不符 → 422 订单不存在或者验证码错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
	public String auth_code;
}