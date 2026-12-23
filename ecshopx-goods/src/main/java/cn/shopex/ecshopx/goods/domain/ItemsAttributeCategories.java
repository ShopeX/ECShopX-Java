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
 * 商品参数分类表（仅用于 attribute_type=item_params 的商品参数归类）。
 */
@Data
@MpTable(value = "items_attribute_categories", comment = "商品参数分类表", indexes = {@MpIndex(name = "ix_company_id", columns = {"company_id"})})
public class ItemsAttributeCategories {

	/** 参数分类id */
	@MpId(value = "attribute_category_id", type = IdType.AUTO, columnType = "bigint", comment = "参数分类id")
	private Long attributeCategoryId;

	/** 公司ID */
	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 参数分类名称 */
	@MpField(value = "category_name", columnType = "string", comment = "参数分类名称")
	private String categoryName;

	@MpField(value = "created", columnType = "integer")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", nullable = true)
	private Integer updated;
}
