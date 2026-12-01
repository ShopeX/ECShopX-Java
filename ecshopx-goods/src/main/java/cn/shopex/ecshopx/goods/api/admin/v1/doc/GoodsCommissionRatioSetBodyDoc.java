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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金费率请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.setCommissionRatio}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。
 * goods_id：null/空白 → 0；数字/数字串（非数字 → 包装 422「goods_id 无效」；**无 >0 校验、无商品存在性校验**）。
 * commission_ratio：null/空白 → 0；百分比 0–100（<0 或 >100 → 包装 422「佣金比例必须大于0小于100」，边界 0/100 允许；非数字 → 包装 422「commission_ratio 格式错误」）；
 * setScale(2, HALF_UP) ×100 后以 commission_type="1"（比例）upsert items_commission（type=goods，commission_conf={"commission":scaled}）。
 */
@Schema(
		name = "GoodsCommissionRatioSetBody",
		description = "佣金费率请求体（goods_id/commission_ratio；JSON 时同名 query 键被 body 覆盖）")
public class GoodsCommissionRatioSetBodyDoc {

	@Schema(
			description = "产品 SPU ID（数字/数字串；null/空白 → 0；非数字 → 包装 422「goods_id 无效」；无 >0 校验、无商品存在性校验）",
			example = "11")
	public Object goods_id;

	@Schema(
			description =
					"佣金比例（百分比；null/空白 → 0；允许 0–100（边界含），<0 或 >100 → 包装 422「佣金比例必须大于0小于100」；"
							+ "非数字 → 包装 422「commission_ratio 格式错误」；保留两位小数 HALF_UP 后 ×100 存储）",
			example = "10.00")
	public Object commission_ratio;
}