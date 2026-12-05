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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购活动商品列表行基础键（selectActivityItemRows 22 列：employee_purchase_activity_items 12 列 + LEFT JOIN items 10 列）。
 * spec_items 元素即本行去掉 spec_items/total_item_spec 的拷贝（copyRowForSpecItems；拷贝发生在 total_item_spec 写入前）。
 * pics JSON 解码（parsePicsJson）；front 分支不写 item_spec_desc、不做分销库存覆写。
 */
@Schema(name = "EmployeeActivityItemsListSpecRow", description = "活动商品行基础 22 键（亦为 spec_items 元素键集）")
public class EmployeeActivityItemsListSpecRowDoc {

	@Schema(description = "活动 id", example = "5")
	public Long activity_id;

	@Schema(description = "商品 SKU id", example = "101")
	public Long item_id;

	@Schema(description = "产品 SPU id", example = "11")
	public Long goods_id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "活动价（分）", example = "9000", nullable = true)
	public Integer activity_price;

	@Schema(description = "活动库存", example = "50", nullable = true)
	public Integer activity_store;

	@Schema(description = "每人限额（分）", example = "50000")
	public Integer limit_fee;

	@Schema(description = "每人限购数量", example = "2")
	public Integer limit_num;

	@Schema(description = "排序值", example = "0")
	public Integer sort;

	@Schema(description = "上下架（**本端点恒 1**：SQL 固定 shelf_status=1）", example = "1")
	public Integer shelf_status;

	@Schema(description = "活动商品创建时间（秒，可 null）", example = "1767139200", nullable = true)
	public Integer created;

	@Schema(description = "活动商品更新时间（秒，可 null；decorate 原样回写）", nullable = true)
	public Integer updated;

	@Schema(description = "商品名", example = "口罩")
	public String item_name;

	@Schema(description = "产品编号（可 null）", nullable = true)
	public String goods_bn;

	@Schema(description = "商品编号（可 null）", example = "BN001", nullable = true)
	public String item_bn;

	@Schema(description = "是否单规格（DB 串原样 true/false；false/0 视为多规格）", example = "true")
	public String nospec;

	@Schema(description = "goods 原始库存（可 null；**本端点不做分销库存覆写**）", example = "100", nullable = true)
	public Integer store;

	@Schema(description = "goods 销售价（分，可 null）", example = "10000", nullable = true)
	public Integer price;

	@Schema(description = "商品图（DB JSON 串解码为数组/对象；null/空串/解析失败 → null）", nullable = true)
	public Object pics;

	@Schema(description = "默认 SKU id", example = "0")
	public Long default_item_id;

	@Schema(description = "是否药品（0/1）", example = "0")
	public Integer is_medicine;

	@Schema(description = "是否处方药（0/1）", example = "0")
	public Integer is_prescription;
}
