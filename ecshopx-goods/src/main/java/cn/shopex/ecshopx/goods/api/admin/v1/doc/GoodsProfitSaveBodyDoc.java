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
 * 仅 OpenAPI 文档；导购分润保存请求体（{@code @FlexibleBody Map}，**body 直传服务，不与 query 合并**）。
 * 证据：{@code ItemsProfitController.saveGoodsProfit}：company_id 经控制器 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。
 * {@code ItemsProfitSaveService.save}（事务）：profit_conf 必须为 String（否则 → profit_conf 必须为 JSON 字符串）；
 * trim 空白/非法 JSON/根非数组非对象/空条目/条目非对象 → 导购分润配置错误；根数组取元素、根对象取 values 为条目；
 * 条目固定键：item_id（数字/数字串，缺失/空白/非数字 → 导购分润配置错误；本公司行不存在 → 商品不存在）、
 * profit_type（0 默认/1 比例/2 金额；null/空白 → 0；非法 → 分润类型错误）、
 * profit_conf_profit/profit_conf_popularize_profit（type≠0 必填，数字/数字串，缺失/非法 → 导购分润配置错误）、
 * price（type=1 必填，整数，缺失/非法 → 导购分润配置错误）。
 * 先删 items_profit 后插入（type≠0）；type=1 profit_fee=popularize/100×price DOWN，type=2 profit_fee=popularize DOWN，
 * 更新 items.profit_type（2/3）+profit_fee；type=0 走类目分润/分销配置默认链路（items.profit_type 1/0 + 比例）。
 */
@Schema(
		name = "GoodsProfitSaveBody",
		description = "导购分润保存请求体（profit_conf 必填 JSON 字符串；body 直传，不与 query 合并）")
public class GoodsProfitSaveBodyDoc {

	@Schema(
			description =
					"分润配置 JSON 字符串（必填；非 String → 包装 422「profit_conf 必须为 JSON 字符串」；空白/非法 JSON/根非数组非对象/空条目/条目非对象 → 包装 422「导购分润配置错误」）。"
							+ "结构：数组 [条目] 或对象 {任意键:条目}（取 values）；条目固定键："
							+ "item_id（必填，SKU 商品 ID，数字/数字串；本公司行不存在 → 包装 422「商品不存在」）、"
							+ "profit_type（0 默认/1 比例/2 金额；null/空白 → 0；其他值 → 包装 422「分润类型错误」）、"
							+ "profit_conf_profit（type≠0 必填，导购分润，数字/数字串）、"
							+ "profit_conf_popularize_profit（type≠0 必填，推广分润，数字/数字串；缺失/非法 → 包装 422「导购分润配置错误」）、"
							+ "price（type=1 必填，销售价整数分，用于 profit_fee=popularize/100×price；缺失/非法 → 包装 422「导购分润配置错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example =
					"[{\"item_id\":101,\"profit_type\":1,\"profit_conf_profit\":\"10\",\"profit_conf_popularize_profit\":\"5\",\"price\":10000},"
							+ "{\"item_id\":102,\"profit_type\":0}]")
	public String profit_conf;
}