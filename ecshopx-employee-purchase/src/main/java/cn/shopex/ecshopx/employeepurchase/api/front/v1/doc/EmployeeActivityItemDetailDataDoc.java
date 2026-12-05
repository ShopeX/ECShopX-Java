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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDetailRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；内购活动商品详情 data（allOf 复用 goods 商品详情行 GoodsItemsDetailRow〔含基础行 GoodsItemsListRow〕+ 内购覆盖/新增键）。
 * 基座 = GoodsItemsDetailFacadeService.getDetail 返回的 goods 详情（分支/键集见 GoodsItemsDetailRow javadoc）；本类仅列内购覆写与新增。
 * 条件形态：attribute_ids 命中 enricher 时移除基础 attribute_ids/attr_values_custom 并新增 item_params_list/item_spec_list；
 * distributor_name 在 platform 分支被移除；nospec=false/0 时主行 store 为 SKU 之和。活动未含该商品时：无 activity_price 键、limit 两键 0、store 0、approve_status=instock。
 */
@Schema(name = "EmployeeActivityItemDetailData", allOf = {GoodsItemsDetailRowDoc.class})
public class EmployeeActivityItemDetailDataDoc {

	@Schema(description = "活动类型（**恒 employee_purchase**）", example = "employee_purchase")
	public String activity_type;

	@Schema(description = "活动信息（31 固定键；buildActivityInfoMap）")
	public EmployeeActivityItemInfoDoc activity_info;

	@Schema(description = "活动价（分；**覆盖**：在架 activity_items.activity_price；下架/无活动行不输出该键）", example = "9000", nullable = true)
	public Integer activity_price;

	@Schema(description = "库存（**覆盖**：不共享库存且在架 → activity_store（null → 0）；下架/无活动行 → 0；共享库存且在架保留 goods 原值；nospec 判定多规格时 → 各 SKU store 之和）", example = "50")
	public Long store;

	@Schema(description = "商品状态（**覆盖**：下架/无活动行 → instock；在架保留 goods 聚合态）", example = "onsale")
	public String approve_status;

	@Schema(description = "每人限购数量（**恒输出**：activity_items.limit_num；null/下架/无活动行 → 0）", example = "2")
	public Integer limit_num;

	@Schema(description = "每人限额（分；**恒输出**：activity_items.limit_fee；null/下架/无活动行 → 0）", example = "50000")
	public Integer limit_fee;

	@Schema(description = "公司默认货币（5 固定键 + 条件 use_platform；getCur 缺省自动插 CNY 行）")
	public EmployeeActivityItemCurDoc cur;

	@Schema(description = "销量（**恒输出**：goods item_total_sales 非 null 取其值，否则 goods sales（可 null））", example = "12", nullable = true)
	public Integer sales;

	@Schema(description = "汇率展示开关（Redis TradeRateSetting:companyId.rate_status 严格布尔；缺键/解析失败 false）", example = "false")
	public Boolean rate_status;

	@Schema(description = "销量展示开关（Redis ItemSalesSetting:companyId.item_sales_status；缺键/解析失败 true）", example = "true")
	public Boolean sales_setting;

	@Schema(description = "库存展示开关（Redis ItemStoreSetting:companyId.item_store_status；缺键/解析失败 true）", example = "true")
	public Boolean store_setting;

	@Schema(description = "活动店铺 id（**覆盖**：activity.distributor_id Long 化；null → 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "多规格 SKU 行（**覆盖**：基础 goods SKU 行 + 活动覆盖键；单规格 []）")
	public java.util.List<EmployeeActivityItemSpecRowDoc> spec_items;
}
