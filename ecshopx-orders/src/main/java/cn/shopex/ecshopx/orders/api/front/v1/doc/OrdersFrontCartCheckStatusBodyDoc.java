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
 * 仅 OpenAPI 文档；H5 改勾选状态请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**）。
 * 证据：CartController.updateCartCheckStatus（parseCartIdsStrictLong/resolveIsCheckedLoose）
 * → WxappUpdateCartCheckStatusService.updateCartCheckStatus ——
 * 读取 cart_id/is_checked/buy_user_id 三键；company_id/user_id 取自 JWT claims。
 * cart_id **必填**：单值/逗号串/数组，每段严格正 Long（缺失/null/空白/"0"/≤0/非数字 → 嵌入 422 购物车参数错误）。
 * is_checked 宽松 Boolean（null/""/"false"/"0"/false/0 → false；其他 → true）。
 * **buy_user_id≠0 时替换目标 user_id（代改）**。
 * 副作用：UPDATE orders_cart.is_checked（IN cart_id + user + company 且当前值≠目标值）；data.status=影响行数。
 */
@Schema(name = "OrdersFrontCartCheckStatusBody", description = "改勾选状态入参（query/body 等价合并，body 优先；cart_id 必填）")
public class OrdersFrontCartCheckStatusBodyDoc {

	@Schema(description = "购物车行 ID（**必填**；单值/逗号串/数组；每段严格正 Long；缺失/0/空白/非数字 → 嵌入 422 购物车参数错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "9001,9002")
	public Object cart_id;

	@Schema(description = "目标勾选状态（宽松 Boolean：null/空串/\"false\"/\"0\"/false/0 → false；其他值 → true；缺省 false）", example = "true")
	public Object is_checked;

	@Schema(description = "代改目标会员 ID（宽松 Long；≠0 时**替换**目标 user_id；缺省 0=当前登录用户）", example = "0")
	public Object buy_user_id;
}