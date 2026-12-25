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

package cn.shopex.ecshopx.orders.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/** 评价标签词关联产品表 */
@Data
@MpTable(
		value = "trade_rate_lexicon_goods",
		comment = "评价标签词关联产品表",
		indexes = {@MpIndex(name = "idx_company_goods", columns = {"company_id", "goods_id"})},
		uniqueIndexes = {@MpIndex(name = "uk_lexicon_goods", columns = {"lexicon_id", "goods_id"})})
public class TradeRateLexiconGoods {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "lexicon_id", columnType = "bigint", comment = "词条id")
	private Long lexiconId;

	@MpField(value = "goods_id", columnType = "bigint", comment = "产品SPU ID")
	private Long goodsId;
}
