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

package cn.shopex.ecshopx.goods.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 三级销售分类自定义商品排序表（按 {@code company_id + category_id + goods_id} SPU 唯一锚定）。
 */
@Data
@MpTable(
		value = "goods_category_item_sort",
		comment = "三级销售分类自定义商品排序表",
		indexes = {
			@MpIndex(name = "ix_cat_item_sort_order", columns = {"company_id", "category_id", "custom_sort"}),
			@MpIndex(name = "ix_cat_item_sort_goods", columns = {"company_id", "goods_id"})
		},
		uniqueIndexes = {
			@MpIndex(name = "uk_cat_item_sort_cat_goods", columns = {"company_id", "category_id", "goods_id"})
		})
public class GoodsCategoryItemSort {

	/** 主键ID */
	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "主键ID")
	private Long id;

	/** 公司ID */
	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 三级销售分类ID */
	@MpField(value = "category_id", columnType = "bigint", comment = "三级销售分类ID")
	private Long categoryId;

	/** 商品SPU ID */
	@MpField(value = "goods_id", columnType = "bigint", comment = "商品SPU ID")
	private Long goodsId;

	/** 自定义排序值(正整数，越小越靠前) */
	@MpField(value = "custom_sort", columnType = "integer", comment = "自定义排序值(正整数，越小越靠前)")
	private Integer customSort;

	/** 创建时间(秒) */
	@MpField(value = "created", columnType = "integer", comment = "创建时间(秒)")
	private Integer created;

	/** 更新时间(秒) */
	@MpField(value = "updated", columnType = "integer", nullable = true, comment = "更新时间(秒)")
	private Integer updated;
}
