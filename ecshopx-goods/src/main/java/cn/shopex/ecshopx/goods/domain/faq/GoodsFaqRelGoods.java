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

package cn.shopex.ecshopx.goods.domain.faq;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

@Data
@MpTable(
		value = "goods_faq_rel_goods",
		comment = "商品FAQ关联商品",
		indexes = {
			@MpIndex(
					name = "uk_goods_faq_rel_faq_goods",
					columns = {"faq_id", "goods_id"},
					unique = true),
			@MpIndex(
					name = "ix_goods_faq_rel_company_goods",
					columns = {"company_id", "goods_id"})
		})
public class GoodsFaqRelGoods {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "主键ID")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "faq_id", columnType = "bigint", comment = "FAQ ID")
	private Long faqId;

	@MpField(value = "goods_id", columnType = "bigint", comment = "商品SPU ID")
	private Long goodsId;

	@MpField(value = "created", columnType = "integer", comment = "创建时间(秒)")
	private Integer created;
}
