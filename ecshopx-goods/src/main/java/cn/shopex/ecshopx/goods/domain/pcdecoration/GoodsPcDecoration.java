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

package cn.shopex.ecshopx.goods.domain.pcdecoration;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 商品 PC 端图文详情组件式装修配置表（SPU 级：{@code company_id + goods_id + distributor_id} 唯一）。
 */
@Data
@MpTable(
		value = "goods_pc_decoration",
		comment = "商品PC端装修区块配置表",
		uniqueIndexes = {
			@MpIndex(
					name = "uk_goods_pc_dec_company_goods_dist",
					columns = {"company_id", "goods_id", "distributor_id"})
		})
public class GoodsPcDecoration {

	/** 主键ID */
	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "主键ID")
	private Long id;

	/** 公司ID */
	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 商品SPU ID */
	@MpField(value = "goods_id", columnType = "bigint", comment = "商品SPU ID")
	private Long goodsId;

	/** 店铺ID，平台默认0 */
	@MpField(value = "distributor_id", columnType = "bigint", comment = "店铺ID，平台默认0", defaultValue = "0")
	private Long distributorId = 0L;

	/** 是否启用：1启用（组件式），0停用（切回富文本时保留草稿） */
	@MpField(
			value = "is_enabled",
			columnType = "integer",
			comment = "是否启用：1启用（组件式），0停用（切回富文本时保留草稿）",
			defaultValue = "1")
	private Integer isEnabled = 1;

	/** PC端装修挂件数组JSON */
	@MpField(
			value = "widgets_json",
			columnType = "mediumtext",
			nullable = true,
			comment = "PC端装修挂件数组JSON")
	private String widgetsJson;

	/** 挂件数量冗余统计 */
	@MpField(
			value = "widget_count",
			columnType = "integer",
			comment = "挂件数量冗余统计（供详情页轻量判断configured）",
			defaultValue = "0")
	private Integer widgetCount = 0;

	/** 乐观锁版本号 */
	@MpField(value = "version", columnType = "integer", comment = "乐观锁版本号", defaultValue = "1")
	private Integer version = 1;

	/** 创建时间(秒) */
	@MpField(value = "created", columnType = "integer", comment = "创建时间(秒)")
	private Integer created;

	/** 更新时间(秒) */
	@MpField(value = "updated", columnType = "integer", nullable = true, comment = "更新时间(秒)")
	private Integer updated;
}
