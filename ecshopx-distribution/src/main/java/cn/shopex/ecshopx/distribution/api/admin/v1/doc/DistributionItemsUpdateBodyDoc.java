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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；配置店铺价格或库存请求体（{@code @FlexibleBody Map}，DistributorController:2875-2943 →
 * DistributorItemsUpdateParamParser.parse + DistributorItemsUpdateOrchestratorImpl.update）。
 * distributor_id 必填（数组/单值；空 → 422「请选择店铺」）；goods_id（单个/数组/JSON 数组字符串，优先于 item_id）/item_id 至少其一（否则 422「请先选择商品」）；
 * is_default 存在时按 item_id 解析 goods_id（缺失 → 422「缺少必填字段: goods_id」）；is_can_sale/is_total_store/store/price 为可选列补丁。
 * operator_type/company_id/merchant_id 由 JWT 注入 merged（非用户请求体字段）。
 */
@Schema(name = "DistributionItemsUpdateBody")
public class DistributionItemsUpdateBodyDoc {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "店铺（分销员）ID"),
			arraySchema = @Schema(description = "店铺 ID（必填，数组/单值；空 → 422「请选择店铺」）"))
	public List<Long> distributor_id;

	@Schema(
			description = "商品 SPU ID（可选；单个数字/数组/JSON 数组字符串，优先于 item_id；非法 → 422「参数错误」）",
			nullable = true,
			example = "[1,2]")
	public Object goods_id;

	@Schema(description = "商品 SKU ID（可选；goods_id 缺省时生效；均缺 → 422「请先选择商品」）", nullable = true, example = "1")
	public Long item_id;

	@Schema(description = "默认商品标记（可选；键存在时按 item_id 解析 goods_id，解析失败 → 422「缺少必填字段: goods_id」）", nullable = true, example = "1")
	public Object is_default;

	@Schema(description = "是否可售（可选；true/\"true\" 归一为 true；供应商商品不可售 → 422）", nullable = true, example = "true")
	public Boolean is_can_sale;

	@Schema(description = "是否共享总库存（可选；true/\"true\" 归一为 true）", nullable = true, example = "false")
	public Boolean is_total_store;

	@Schema(description = "库存（可选；非法 → 422「参数错误」；仅改库存时由 ItemStore 事件驱动同步）", nullable = true, example = "10")
	public Long store;

	@Schema(description = "价格（可选，单位分；非法 → 422「参数错误」；改价触发搜索索引更新）", nullable = true, example = "1000")
	public Long price;
}