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


package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出商品信息请求体（ExportItemsController.exportItemsData，
 * PointsmallAdminRequestMerge：JSON CT → query+body 覆盖；非 JSON 有 body 仅 body，无 body 仅 query）。
 * 消费键证据 PointsmallExportItemsDataServiceImpl.submit:52-152（goods bundle 实现）。
 * 真值判定 ValuePresence.hasEffectiveValue（null/false/0/"0"/空集合 → 无效）。
 * **category 树空 / item_bn 预查空 → 不入队，直接返回 {list:[],total_count:0} 空预览**。
 * 其余整理为 filter 入队 PointsmallItemsExportFileJob（local SYNC / 否则 ASYNC Redis slow）。
 */
@Schema(name = "PointsmallGoodsExportBody")
public class PointsmallGoodsExportBodyDoc {

	@Schema(description = "运费模板 ID（真值〔非 null/false/0/\"0\"/空〕→ int 精确；非数字 →  NumberFormatException 500）", example = "0")
	public Object templates_id;

	@Schema(description = "产地地区 ID（String 原样 / List・数组逗号拼接）", example = "")
	public Object regions_id;

	@Schema(description = "商品名关键词（真值 → item_name contains 模糊）", example = "")
	public Object keywords;

	@Schema(description = "是否单规格（**键存在即透传**，无真值判断）", example = "true")
	public Object nospec;

	@Schema(description = "状态（真值；processing/rejected → audit_status，其他 → approve_status 精确）", example = "onsale")
	public Object approve_status;

	@Schema(description = "商品 ID（真值；单值/List/Map values → Long 列表；与 category 结果交集）", example = "")
	public Object item_id;

	@Schema(description = "主类目 ID（真值 → 展开点商城类目 ID 集合 → item_category IN）", example = "")
	public Object main_cat_id;

	@Schema(description = "类目 ID（真值 → 类目树 item_id 集合；**空 → 直接返回空预览 {list:[],total_count:0}**；与 item_id 交集）", example = "")
	public Object category;

	@Schema(description = "商品类型（**缺省 services**；null 以外任意值 toString 透传）", example = "services")
	public Object item_type;

	@Schema(description = "库存下限（int 解析失败 → 0 忽略；≠0 → store > 值）", example = "0")
	public Object store_gt;

	@Schema(description = "库存上限（≠0 → store < 值）", example = "0")
	public Object store_lt;

	@Schema(description = "积分下限（数值非 0 → point > int 值）", example = "0")
	public Object price_gt;

	@Schema(description = "积分上限（数值非 0 → point < int 值）", example = "0")
	public Object price_lt;

	@Schema(description = "特殊类型（仅 normal/drug 生效，其他忽略）", example = "normal")
	public Object special_type;

	@Schema(description = "品牌 ID（int ≠0 才精确）", example = "0")
	public Object brand_id;

	@Schema(description = "默认商品货号（真值 → 预查 default_item_id 集合；**查无 → 空预览**；命中转 item_id 过滤）", example = "")
	public Object item_bn;

	@Schema(description = "是否导出 SKU 列表（Boolean 原样或字符串严格 \"true\"）", example = "false")
	public Object is_sku;

}
