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
 * 商品 SPU 扩展配置表（一行一商品：{@code company_id + goods_id} 唯一）。
 *
 * <p>承载 URL 别名（{@code url_key}）、商品描述列表（{@code item_descriptions}）、商品卖点
 * （{@code selling_points}）与分享设置（{@code share_pic}/{@code share_title}/{@code share_desc}），
 * 避免向 {@code items} SKU 表冗余扩列。
 */
@Data
@MpTable(
		value = "goods_ext_config",
		comment = "商品SPU扩展配置表",
		uniqueIndexes = {
			@MpIndex(name = "uk_goods_ext_company_goods", columns = {"company_id", "goods_id"}),
			@MpIndex(name = "uk_goods_ext_company_urlkey", columns = {"company_id", "url_key"})
		})
public class GoodsExtConfig {

	/** 主键ID */
	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "主键ID")
	private Long id;

	/** 公司ID */
	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 商品SPU ID */
	@MpField(value = "goods_id", columnType = "bigint", comment = "商品SPU ID")
	private Long goodsId;

	/** 商品URL别名，仅[a-z0-9-]且非纯数字，NULL=未设置 */
	@MpField(
			value = "url_key",
			columnType = "string",
			length = 255,
			nullable = true,
			comment = "商品URL别名，仅[a-z0-9-]且非纯数字，NULL=未设置")
	private String urlKey;

	/** 商品描述列表JSON数组[{pic,desc}] */
	@MpField(
			value = "item_descriptions",
			columnType = "json_array",
			nullable = true,
			comment = "商品描述列表JSON数组[{pic,desc}]")
	private String itemDescriptions;

	/** 商品卖点JSON数组[string]，默认语文案 */
	@MpField(
			value = "selling_points",
			columnType = "json_array",
			nullable = true,
			comment = "商品卖点JSON数组[string]，默认语文案")
	private String sellingPoints;

	/** 分享图片URL */
	@MpField(value = "share_pic", columnType = "string", length = 500, nullable = true, comment = "分享图片URL")
	private String sharePic;

	/** 分享标题 */
	@MpField(value = "share_title", columnType = "string", length = 255, nullable = true, comment = "分享标题")
	private String shareTitle;

	/** 分享描述 */
	@MpField(value = "share_desc", columnType = "string", length = 500, nullable = true, comment = "分享描述")
	private String shareDesc;

	/** 创建时间(秒) */
	@MpField(value = "created", columnType = "integer", comment = "创建时间(秒)")
	private Integer created;

	/** 更新时间(秒) */
	@MpField(value = "updated", columnType = "integer", nullable = true, comment = "更新时间(秒)")
	private Integer updated;
}
