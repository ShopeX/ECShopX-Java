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
 * 仅 OpenAPI 文档；删关联商品请求体（popularize front PromoterController.deleteRelPromoterGoods，
 * {@code @FlexibleBody(required = false) Map}）。
 *
 * <p>证据：控制器 {@code input = toObjectMap(request)} 后 {@code putAll(body)} —— **同名 body 覆盖 query**；
 * 非 JSON Content-Type 时 form/multipart 字段并入 query。**只读 goods_id 一键**，其余键忽略。
 *
 * <p>服务 {@code PromoterRelGoodsService.deleteRelPromoterGoods} 的 {@code resolveQueryGoodsId}：
 * null / 空白 / 非数字 → **null**，此时删除条件退化为 {@code goods_id IS NULL}；
 * 否则按解析出的 long 等值匹配（**不校验正负，0 与负数都按字面值匹配**）。
 */
@Schema(
		name = "PopularizeFrontDeleteRelGoodsBody",
		description = "删关联商品请求体（1 键；同名 body 覆盖 query）")
public class PopularizeFrontDeleteRelGoodsBodyDoc {

	@Schema(
			description =
					"商品 ID（可选）。trim 后能解析为 long → 删除本人该公司下 goods_id 等于该值的**全部**关联行"
							+ "（**不校验正负**，0/负数按字面匹配）；"
							+ "**缺失/空白/非数字 → 删除条件退化为 goods_id IS NULL**（只删 goods_id 为空的行，不是清空全部）",
			example = "1001")
	public Object goods_id;
}