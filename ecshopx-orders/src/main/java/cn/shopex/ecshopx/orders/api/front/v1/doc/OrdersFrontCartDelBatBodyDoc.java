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
 * 仅 OpenAPI 文档；H5 批量删购物车请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**）。
 * 证据：CartController.deleteCartDataBat → WxappDeleteCartDataService.deleteCartDataBat ——
 * 读取 cart_id_list/buy_user_id 两键；company_id 取自 JWT claims。
 * **默认不按 user_id 过滤**（仅 buy_user_id 真值时加 user_id 等值；宽松真值：Boolean true/非 0 数字/非空非"0"串，
 * 非数字串视为真但 longVal→0 → user_id=0）。
 * cart_id_list：逗号串/数组/Number/Boolean（true→"1"，false/缺省→""）归一逗号串后逐段 OR 匹配
 * （数字段精确 cart_id；空白/非数字段按原文等值，通常无命中）。
 * 副作用：命中行逐条 DELETE orders_cart；无命中也返回成功。
 */
@Schema(name = "OrdersFrontCartDelBatBody", description = "批量删购物车入参（query/body 等价合并，body 优先；2 键均可选）")
public class OrdersFrontCartDelBatBodyDoc {

	@Schema(description = "购物车行 ID 列表（逗号串或数组；元素 Number/数字串精确匹配，Boolean true→1/false→空；缺省/false→空串通常无命中）",
			example = "9001,9002")
	public Object cart_id_list;

	@Schema(description = "目标会员 ID 过滤（宽松真值时才加 user_id 等值过滤；**缺省不按用户过滤**，仅 company+cart_id 匹配；非数字串视为真但归 0）", example = "101")
	public Object buy_user_id;
}