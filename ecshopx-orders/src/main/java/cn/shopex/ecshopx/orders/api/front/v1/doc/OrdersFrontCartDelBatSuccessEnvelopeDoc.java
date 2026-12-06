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
 * 仅 OpenAPI 文档；H5 批量删购物车成功信封（标准 ApiResult，front CartController.deleteCartDataBat）。
 * 证据：控制器恒返回 ApiResult.ok(Map.of("status", true))——data 恒 1 键 status=true（无命中也 true）。
 * 副作用：company_id + cart_id_list OR 段匹配（buy_user_id 真值时另加 user_id 过滤）命中行逐条 DELETE orders_cart。
 * 无业务失败分支；鉴权失败 → 真实 401/403。
 */
@Schema(name = "OrdersFrontCartDelBatSuccessEnvelope")
public class OrdersFrontCartDelBatSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public OrdersFrontCartDelBatDataDoc data;

	@Schema(name = "OrdersFrontCartDelBatData")
	public static class OrdersFrontCartDelBatDataDoc {

		@Schema(description = "恒 true（无命中也 true）", example = "true")
		public Boolean status;
	}
}