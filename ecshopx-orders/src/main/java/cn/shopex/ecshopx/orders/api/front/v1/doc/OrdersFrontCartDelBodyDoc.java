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
 * 仅 OpenAPI 文档；H5 删购物车请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**）。
 * 证据：CartController.deleteCartData → WxappDeleteCartDataService.deleteCartData ——
 * 读取 distributor_id/cart_id/buy_user_id 三键；company_id/user_id 取自 JWT claims。
 * **buy_user_id≠0 时替换删除目标 user_id**（代删语义）；distributor_id 设值时加 shop_id 精确过滤；
 * cart_id 缺省删除该用户（该店）全部行；非数字串按原文 SQL 等值匹配（通常无命中）。
 * 副作用：命中行逐条 DELETE orders_cart；无命中也返回成功。
 */
@Schema(name = "OrdersFrontCartDelBody", description = "删购物车入参（query/body 等价合并，body 优先；3 键均可选）")
public class OrdersFrontCartDelBodyDoc {

	@Schema(description = "购物车行 ID（Number/数字串精确匹配；缺省=删除该用户（该店）全部行；空白/非数字串按原文等值匹配，通常无命中）", example = "9001")
	public Object cart_id;

	@Schema(description = "店铺 ID 过滤（null/false/0/空白 → 不过滤店铺；\"undefined\"/非数字 → 0=仅平台行；数字 → 精确 shop_id）", example = "9")
	public Object distributor_id;

	@Schema(description = "代删目标会员 ID（宽松 Long；≠0 时**替换**删除目标 user_id；缺省 0=当前登录用户）", example = "0")
	public Object buy_user_id;
}