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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；活动商品列表「规格子行」（spec_items 元素，亦为头行基础字段集）。
 * 证据：SQL {@code EmployeePurchaseActivityItemsListQueryMapper.xml selectActivityItemRows}（22 列：ai.* 12 + it.* 10）→
 * {@code EmployeePurchaseActivityItemListService.decorateActivityItemRow}（:338-355，pics 解析为 JSON、多规格追加 item_spec_desc）→
 * {@code copyRowForSpecItems}（:372-376，复制行去掉 spec_items）。
 * 子行不含 spec_items/total_item_spec；store 为 items 原库存（头行在 distributor_id>0 时才覆写）。
 * 列类型证据：ActivityItems / Items 域 @MpField columnType。
 */
@Schema(name = "ActivityItemListSpecItem")
public class ActivityItemListSpecItemDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long activity_id;

	@Schema(description = "商品 SKU ID", example = "100")
	public Long item_id;

	@Schema(description = "商品 SPU ID（按此分组）", example = "50")
	public Long goods_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动价（单位：分）", example = "1000")
	public Integer activity_price;

	@Schema(description = "活动库存数量", example = "99")
	public Integer activity_store;

	@Schema(description = "每人限额（单位：分）", example = "0")
	public Integer limit_fee;

	@Schema(description = "每人限购数量", example = "0")
	public Integer limit_num;

	@Schema(description = "排序值（越大越靠前）", example = "0")
	public Integer sort;

	@Schema(description = "上下架状态：1 上架，0 下架", example = "1")
	public Integer shelf_status;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可空）", example = "1700000000", nullable = true)
	public Integer updated;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "产品编号（可空）", example = "SPU001", nullable = true)
	public String goods_bn;

	@Schema(description = "商品编号", example = "SKU001")
	public String item_bn;

	@Schema(description = "是否单规格（字符串 \"true\"/\"false\"；false/0 视为多规格）", example = "true")
	public String nospec;

	@Schema(description = "库存（items 原库存；头行在 distributor_id>0 时覆写为分销库存）", example = "99")
	public Integer store;

	@Schema(description = "销售价（单位：分）", example = "2000")
	public Integer price;

	@Schema(description = "图片数组（解析自 pics json_array 列；空/非法 → null）", nullable = true)
	public List<Object> pics;

	@Schema(description = "默认商品 ID（可空）", example = "100", nullable = true)
	public Long default_item_id;

	@Schema(description = "是否为药品：0 否，1 是", example = "0")
	public Integer is_medicine;

	@Schema(description = "是否为处方药：0 否，1 是", example = "0")
	public Integer is_prescription;

	@Schema(description = "规格描述（仅多规格行：规格值逗号拼接；单规格行无此键）", example = "红色,XL", nullable = true)
	public String item_spec_desc;
}