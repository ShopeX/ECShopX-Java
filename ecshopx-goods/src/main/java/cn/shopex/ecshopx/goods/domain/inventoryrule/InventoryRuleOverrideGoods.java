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

package cn.shopex.ecshopx.goods.domain.inventoryrule;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 覆盖规则产品关联（SPU 维度）：与 {@link InventoryRuleOverrideDistributor} 组合表示
 * 规则适用范围 = 门店集合 × 产品集合（隐式笛卡尔积，不物化 scope 表）。
 */
@Data
@MpTable(
		value = "inventory_rule_override_goods",
		comment = "门店+商品库存规则产品关联",
		uniqueIndexes = {@MpIndex(name = "uk_inventory_rule_override_goods", columns = {"rule_id", "goods_id"})},
		indexes = {
			@MpIndex(name = "ix_inventory_rule_override_goods_rule", columns = {"rule_id"}),
			@MpIndex(name = "ix_inventory_rule_override_goods_company", columns = {"company_id", "goods_id"})
		})
public class InventoryRuleOverrideGoods {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "rule_id", columnType = "bigint", comment = "规则头ID")
	private Long ruleId;

	@MpField(value = "goods_id", columnType = "bigint", comment = "产品SPU ID")
	private Long goodsId;

	@MpField(value = "created", columnType = "integer")
	private Integer created;
}