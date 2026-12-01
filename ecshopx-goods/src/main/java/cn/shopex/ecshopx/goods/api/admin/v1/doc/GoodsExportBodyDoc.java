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
 * 仅 OpenAPI 文档；导出商品请求体（{@code @FlexibleBody(required=false) Map}；query/form + body 合并，body 覆盖，
 * Activated 选店 distributor_id 注入）。证据：{@code ExportItemsController.exportItemsData} +
 * {@code ExportItemsCodeFilterBuildService.build}（与导出商品码共用过滤构建）+
 * {@code ExportItemsDataOrchestratorService.submitOrEmptyList}。
 * 全部键可选（过滤条件）；export_type 缺省 items（operator_type=supplier 或 item_source=supplier → 强制 supplier_goods；
 * 本接口不做小程序开通校验）；item_holder（supplier/self/platform）归一 item_source，source 兜底；
 * rebate 须 0..3 整数（否则 422「rebate 参数无效」）；item_bn 模糊命中为空 → 成功空列表形态 {list:[],total_count:0}；
 * supplier_name/category/tag_id/distributor_id/item_id 等过滤无命中 → 对应 422 文案。
 * 成功非空 → 派发异步导出任务，返回 {status:true}。
 */
@Schema(
		name = "GoodsExportBody",
		description = "导出商品请求体（全部键可选过滤条件；export_type 缺省 items；item_bn 无命中 → 空列表成功形态）")
public class GoodsExportBodyDoc {

	@Schema(description = "导出类型（可选，缺省 items；operator_type=supplier 或 item_source=supplier 时强制 supplier_goods；本接口不校验小程序开通）",
			example = "items")
	public String export_type;

	@Schema(description = "商品持有方（可选；supplier → item_source=supplier；self/platform → platform；优先于 item_source/source）", example = "self")
	public String item_holder;

	@Schema(description = "商品来源（可选；item_holder 缺失时生效；supplier 走供应商模式）", example = "platform")
	public String item_source;

	@Schema(description = "来源兜底键（可选；item_holder/item_source 均缺失时归一为 item_source）", example = "")
	public String source;

	@Schema(description = "商品类型（可选，缺省 services）", example = "normal")
	public String item_type;

	@Schema(description = "品牌 ID（可选；trim 过滤）", example = "")
	public String brand_id;

	@Schema(description = "消费类型（可选；trim 过滤）", example = "")
	public String consume_type;

	@Schema(description = "运费模板 ID（可选；trim 过滤）", example = "")
	public String templates_id;

	@Schema(description = "返利类型（可选；trim 过滤）", example = "")
	public String rebate_type;

	@Schema(description = "是否无规格（可选；原样透传过滤）", example = "true")
	public Object nospec;

	@Schema(description = "关键词（可选；item_name 缺失时作为商品名模糊过滤）", example = "")
	public String keywords;

	@Schema(description = "商品名称（可选；trim 模糊过滤，优先于 keywords）", example = "")
	public String item_name;

	@Schema(description = "区域 ID（可选；数组/串拼接过滤）", example = "")
	public Object regions_id;

	@Schema(description = "供应商名称（可选；模糊查供应商 ID，无命中 → 嵌入 422「没有符合条件的供应商商品」）", example = "")
	public String supplier_name;

	@Schema(description = "主类目 ID（可选；展开为商品分类键过滤）", example = "")
	public Object main_cat_id;

	@Schema(description = "上架状态（可选；processing/rejected 转 audit_status 过滤，其余按 approve_status）", example = "onsale")
	public String approve_status;

	@Schema(description = "审核状态（可选；PHP truthy 才生效；rebate 值被忽略）", example = "")
	public String audit_status;

	@Schema(description = "返利（可选；须 0..3 整数，否则嵌入 422「rebate 参数无效」）", example = "0")
	public Object rebate;

	@Schema(description = "特殊类型（可选；仅 normal/drug 生效）", example = "normal")
	public String special_type;

	@Schema(description = "分类 ID（可选单值；0 视为不过滤；分类树无商品 → 嵌入 422「指定的分类下没有商品」）", example = "")
	public Object category;

	@Schema(description = "库存大于（可选；整数，非数字 → 真实 500）", example = "")
	public Object store_gt;

	@Schema(description = "库存小于（可选；整数，非数字 → 真实 500）", example = "")
	public Object store_lt;

	@Schema(description = "价格大于（可选；元转分过滤）", example = "")
	public Object price_gt;

	@Schema(description = "价格小于（可选；元转分过滤）", example = "")
	public Object price_lt;

	@Schema(description = "标签 ID（可选，列表/单值；无商品 → 422「指定的标签下没有商品」；与分类交集为空 → 422「没有符合条件的商品」）", example = "")
	public Object tag_id;

	@Schema(description = "门店 ID（可选；merchant 操作员限有效店铺列表，空 → 422「没有符合条件的店铺」；Activated 选店属性注入优先）", example = "")
	public Object distributor_id;

	@Schema(description = "商品 ID（可选，列表/单值；显式指定优先；distributor standard 模型无店铺商品 → 422「不存在店铺商品」）", example = "")
	public Object item_id;

	@Schema(description = "货号/条码（可选；模糊命中商品 ID，**无命中 → 成功空列表形态 {list:[],total_count:0}**）", example = "")
	public String item_bn;
}