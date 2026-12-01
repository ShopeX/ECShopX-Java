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
 * 仅 OpenAPI 文档；批量状态请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.batchUpdateItemStatus}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；JWT operator_type 注入 merged 覆盖 body 同名键；
 * company_id/operator_id 经 readRequiredLong（缺失/非数字 → 包装 422「{key} 缺失或无效」）；merchant_id 可选（null/空白/非数字 → null）；
 * items 为 JSON 串时解码（空白 → []；非法 JSON → 包装 422「items 格式错误」）。
 * {@code GoodsItemsBatchApproveStatusService.batchUpdate}：query 真值 → 过滤选品（替代 items）；否则 items 非真值 → 未指定商品；
 * items 必须为对象数组且每行 goods_id 非空（否则 商品id必填）；status 非空白（否则 状态必填），**无枚举校验，原样写入 items.approve_status**。
 * query 支持键（{@code ExportItemsTagFilterBuildService.buildParamsOptionalForBatchApproveStatus}）：
 * item_type（缺省 services）/rebate（仅 0..3）/brand_id/consume_type/templates_id/rebate_type/nospec/item_name/keywords（item_name 优先）/
 * regions_id/main_cat_id（展开子类目）/approve_status（processing/rejected → audit_status）/special_type（normal/drug）/
 * store_gt/store_lt（整数，非数字 → 真实 500）/price_gt/price_lt（元转分，非数字 → 真实 500）/distributor_id（merchant 取有效店铺交集）/
 * item_id/category（类目树）/tag_id/item_bn（货号/条码模糊）/is_sku；无命中 → Optional.empty → no-op 成功。
 */
@Schema(
		name = "GoodsItemsStatusUpdateBody",
		description = "批量状态请求体（status 必填；items 与 query 二选一；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsStatusUpdateBodyDoc {

	@Schema(
			description =
					"商品列表（query 缺省时必填；对象数组 [{goods_id}] 或 JSON 串；goods_id 为产品 SPU ID，数字/数字串；"
							+ "串空白 → [] → 包装 422「未指定商品」；非法 JSON → 包装 422「items 格式错误」；"
							+ "非数组/元素非对象/goods_id 缺省/空白/非数字 → 包装 422「商品id必填」）",
			example = "[{\"goods_id\":11},{\"goods_id\":12}]")
	public Object items;

	@Schema(
			description =
					"过滤选品（可选，替代 items；对象或 JSON 对象串；真值判定：null/false/0/\"\"/\"0\"/空集合/空 map → 假；其他类型 → 包装 422「参数类型错误」；"
							+ "非法 JSON/非对象根 → 视为缺省）。支持键：item_type（缺省 services）、rebate（仅 0..3，其余忽略）、brand_id、consume_type、"
							+ "templates_id、rebate_type、nospec、item_name/keywords（item_name 优先，LIKE）、regions_id（数组/串逗号拼接）、"
							+ "main_cat_id（单值/数组末位，展开子类目）、approve_status（processing/rejected → audit_status，其余 approve_status）、"
							+ "special_type（仅 normal/drug）、store_gt/store_lt（整数，非数字 → 真实 500）、price_gt/price_lt（元转分，非数字 → 真实 500）、"
							+ "distributor_id（merchant 操作员取有效店铺交集，空 → no-op；distributor+standard 取店铺关联商品）、item_id（单值/数组）、"
							+ "category（单值，类目树商品 ID）、tag_id（单值/数组）、item_bn（货号/条码模糊）、is_sku（\"true\" → SKU 模式，查询前移除）。"
							+ "过滤无命中 → no-op 成功（data.status=true）",
			example = "{\"item_type\":\"normal\",\"approve_status\":\"instock\"}")
	public Object query;

	@Schema(
			description =
					"目标状态（必填；trim 后非空白，否则 → 包装 422「状态必填」；**代码不校验枚举，原样写入 items.approve_status**；"
							+ "库值枚举：onsale 上架 / offline_sale 下架 / instock 仓库中 / only_show 仅展示；"
							+ "onsale → 供应商商品不可售守卫；非 instock → 处方药守卫（医药行业配置/审核通过））",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "onsale")
	public String status;
}