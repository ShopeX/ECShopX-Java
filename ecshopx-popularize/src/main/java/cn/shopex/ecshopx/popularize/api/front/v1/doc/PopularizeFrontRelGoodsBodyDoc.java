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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；关联商品请求体（popularize front PromoterController.relPromoterGoods，
 * {@code @FlexibleBody(required = false) Map}）。
 *
 * <p>证据：控制器 {@code input = toObjectMap(request)} 后 {@code putAll(body)} —— **同名 body 覆盖 query**；
 * 非 JSON Content-Type 时 form/multipart 字段并入 query。**只读 goods_id 一键**，其余键忽略。
 *
 * <p>服务 {@code PromoterRelGoodsService.relPromoterGoods} 用两套解析：
 * <ul>
 *   <li>{@code resolveQueryGoodsId}（查重条件）：null/空白/非数字 → null → 查重条件为 {@code goods_id IS NULL}；
 *       否则按解析出的 long 等值（**不校验正负**）</li>
 *   <li>{@code resolveInsertGoodsId}（落库值）：空白/非数字/**≤0** → null → **不插入**</li>
 * </ul>
 * 仅当「查重 LIMIT 1 无命中」且「落库值非 null」时才 INSERT。
 */
@Schema(
		name = "PopularizeFrontRelGoodsBody",
		description = "关联商品请求体（1 键；同名 body 覆盖 query）")
public class PopularizeFrontRelGoodsBodyDoc {

	@Schema(
			description =
					"商品 ID（可选，但**缺失/空白/非数字/≤0 时不会新增任何行**，接口仍返回 status=true）。"
							+ "查重条件：能解析为 long 时按字面等值（不校验正负），否则退化为 goods_id IS NULL；"
							+ "本人该公司下已有匹配行 → 不插入（幂等）；无匹配且解析值为正 → INSERT 一行",
			example = "1001")
	public Object goods_id;
}