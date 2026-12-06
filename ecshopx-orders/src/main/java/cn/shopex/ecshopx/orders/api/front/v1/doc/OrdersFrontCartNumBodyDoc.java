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
 * 仅 OpenAPI 文档；H5 改商品数量请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**）。
 * 证据：CartController.updateCartNum → WxappUpdateCartNumService.updateCartNum ——
 * 读取 cart_id/num/buy_user_id/isShopScreen 四键；company_id/user_id 取自 JWT claims。
 * cart_id **必填**严格正 Long（null/false/0/≤0/空白/"0"/非数字 → 嵌入 422 参数错误）；
 * num 缺省视为 0=删除该行；有键严格 Int（null → 嵌入 400 提交购物车数据有误；非数字 → 嵌入 400 参数非法）；
 * num>0 走加购核心 addCartDirect（isAccumulate=false 覆盖数量；行原 shop_type/shop_id/activity/items_id 回传，全量校验链同加购）；
 * **buy_user_id≠0 时替换目标 user_id（代改）**；isShopScreen 透传加购核心（缺省 0）。
 * 行未命中/回读缺失 → 嵌入 422 数据错误。副作用：UPDATE（经加购核心）或 DELETE orders_cart。
 */
@Schema(name = "OrdersFrontCartNumBody", description = "改商品数量入参（query/body 等价合并，body 优先；cart_id 必填）")
public class OrdersFrontCartNumBodyDoc {

	@Schema(description = "购物车行 ID（**必填**严格正 Long；null/false/0/空白/非数字 → 嵌入 422 参数错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "9001")
	public Object cart_id;

	@Schema(description = "新数量（缺省 0=**删除该行**返回 {status:true}；>0 覆盖数量（不累加）；null → 嵌入 400；非数字串 → 嵌入 400 参数非法；≤0 删除）", example = "3")
	public Object num;

	@Schema(description = "代改目标会员 ID（宽松 Long；≠0 时**替换**目标 user_id；缺省 0=当前登录用户）", example = "0")
	public Object buy_user_id;

	@Schema(description = "大屏标记（透传加购核心；缺省 0）", example = "0")
	public Object isShopScreen;
}