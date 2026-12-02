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
 * 仅 OpenAPI 文档；导出标签请求体（{@code @FlexibleBody(required=false) Map}，全部键可选过滤）。
 * 证据：{@code ExportItemsController.exportItemsTagData}：AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver
 * （application/json 时 query + body 合并，body 覆盖同名键；非 JSON 取 body，无 body 取 query/form；Activated 选店 distributor_id 注入）；
 * normalizeItemSource（item_holder=supplier → item_source=supplier；self/platform → platform；否则 item_source/source 兜底）
 * **但本端点过滤构建不读取 item_source**；company_id/operator_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「{key} 缺失或无效」）；
 * merchant_id 可选（非数字 → null）。
 * {@code ExportItemsTagFilterBuildService.build}：platformPath 仅由 JWT operator_type≠supplier 决定；
 * distributor 操作员 distributor_id 缺省/0 → JWT 当前店补全；rebate 仅 0..3 生效（非法忽略，不报错）；
 * category/tag_id/item_bn 无命中 → 空列表形态；merchant 有效店铺交集为空 → 包装 422「导出有误,暂无数据导出」；
 * distributor 操作员 standard 模式无店铺商品 → 包装 422「不存在店铺商品」。
 * export_type/is_sku 本端点不读取。
 */
@Schema(
		name = "GoodsTagExportBody",
		description = "导出标签入参（全部键可选过滤；同名 query/form 键被 body 覆盖；Activated 选店 distributor_id 自动注入）")
public class GoodsTagExportBodyDoc {

	@Schema(description = "商品类型（可选，缺省 services；normal 普通商品）", example = "normal")
	public String item_type;

	@Schema(description = "推广商品（可选；仅 0..3 整数生效；非数字/越界忽略不报错）", example = "0")
	public Object rebate;

	@Schema(description = "品牌 ID（可选；trim 字符串透传过滤）", example = "1")
	public String brand_id;

	@Schema(description = "核销类型（可选；every/all；trim 透传）")
	public String consume_type;

	@Schema(description = "运费模板 ID（可选；trim 透传）")
	public String templates_id;

	@Schema(description = "分佣计算方式（可选；trim 透传）")
	public String rebate_type;

	@Schema(description = "是否单规格（可选；键存在即原样透传）")
	public Object nospec;

	@Schema(description = "商品名称（可选；trim 过滤；优先于 keywords）")
	public String item_name;

	@Schema(description = "关键词（可选；item_name 为空时 trim 后作为 item_name 过滤）")
	public String keywords;

	@Schema(description = "产地地区 ID（可选；数组 → 逗号拼接；字符串 trim 透传）", example = "1,2")
	public Object regions_id;

	@Schema(description = "主类目 ID（可选；数组取最后一个；非数字忽略；展开为分类键过滤）")
	public Object main_cat_id;

	@Schema(description = "上架状态（可选；processing/rejected → 转 audit_status 过滤；其余 onsale/offline_sale/instock/only_show）")
	public String approve_status;

	@Schema(description = "特殊类型（可选；仅 normal/drug 生效，其余忽略）")
	public String special_type;

	@Schema(description = "库存大于（可选；整数；非数字 → 真实 500）")
	public Object store_gt;

	@Schema(description = "库存小于（可选；整数；非数字 → 真实 500）")
	public Object store_lt;

	@Schema(description = "价格大于（可选；元转分；非数字 → 真实 500）")
	public Object price_gt;

	@Schema(description = "价格小于（可选；元转分；非数字 → 真实 500）")
	public Object price_lt;

	@Schema(
			description =
					"店铺 ID（可选；all_distributor → 全公司店铺；数组 → IN（元素非数字 → 真实 500）；正数 → IN 单值；"
							+ "0/缺省/非数字 → admin/staff 回落 distributor_id=0，其余不加店铺过滤；"
							+ "merchant 操作员与有效店铺求交（空 → 包装 422「导出有误,暂无数据导出」）；"
							+ "distributor 操作员缺省/0 → JWT 当前店补全（非数字 → 真实 500）；Activated 选店值自动注入）",
			example = "0")
	public Object distributor_id;

	@Schema(
			description =
					"商品 ID（可选；数组（非法元素跳过）/逗号分隔串（非数字 → 真实 500）；显式有效时与分类・标签・货号结果求交，"
							+ "且店铺过滤为 0/空时移除店铺过滤）",
			example = "101,102")
	public Object item_id;

	@Schema(description = "分类 ID（可选；单值；非数字/0 忽略；分类树商品 ID 并集；无命中 → 空列表形态）")
	public Object category;

	@Schema(description = "标签 ID（可选；单值/数组；非法忽略；标签关联商品为空 → 空列表形态；与既有命中求交）", example = "1")
	public Object tag_id;

	@Schema(description = "货号（可选；trim；货号/条码模糊预查默认商品 ID（supplier 操作员查 supplier_items）；无命中 → 空列表形态）")
	public String item_bn;

	@Schema(description = "商品持有方（可选；supplier/self/platform → 归一 item_source；**本端点过滤不读取 item_source，仅归一不生效**）")
	public String item_holder;

	@Schema(description = "商品来源（可选；trim 归一；**本端点过滤不读取**）")
	public String item_source;

	@Schema(description = "来源兜底键（可选；item_holder/item_source 缺省时归一为 item_source；**本端点过滤不读取**）")
	public String source;
}