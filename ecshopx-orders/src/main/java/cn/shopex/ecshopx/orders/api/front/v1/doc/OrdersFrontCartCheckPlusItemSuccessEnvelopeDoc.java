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
 * 仅 OpenAPI 文档；H5 加价购勾选成功信封（标准 ApiResult，front CartController.checkPlusItem）。
 * 证据：控制器恒返回 ApiResult.ok(Map.of("status", true))——data 恒 1 键 status=true。
 * 副作用：写 Redis plusbuy:sha1(companyId+"userId"+userId+"marketingId"+marketingId)（无 TTL），
 * 值=校验后的 item_id（无匹配/取消 → "0"）；购物车列表 plus_buy_activity.plus_item 读取该键。
 * 无业务失败分支（解析失败静默归 0/null，不抛异常）；鉴权失败 → 真实 401/403。
 */
@Schema(name = "OrdersFrontCartCheckPlusItemSuccessEnvelope")
public class OrdersFrontCartCheckPlusItemSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "勾选结果（恒 1 键）")
	public OrdersFrontCartCheckPlusItemDataDoc data;

	@Schema(name = "OrdersFrontCartCheckPlusItemData")
	public static class OrdersFrontCartCheckPlusItemDataDoc {

		@Schema(description = "恒 true（校验失败也返回 true，Redis 存 0）", example = "true")
		public Boolean status;
	}
}