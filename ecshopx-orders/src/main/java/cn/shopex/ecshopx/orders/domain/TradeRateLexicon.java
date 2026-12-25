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

/** 评价词库词条表 */
@Data
@MpTable(
		value = "trade_rate_lexicon",
		comment = "评价词库词条表",
		indexes = {@MpIndex(name = "idx_company_type", columns = {"company_id", "word_type"})},
		uniqueIndexes = {
			@MpIndex(name = "uk_company_type_name", columns = {"company_id", "word_type", "word_name"})
		})
public class TradeRateLexicon {

	@MpId(value = "lexicon_id", type = IdType.AUTO, columnType = "bigint", comment = "词条id")
	private Long lexiconId;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "word_type", columnType = "string", length = 20, comment = "词条类型。TAG:标签词；FORBIDDEN:禁用词；SENSITIVE:敏感词")
	private String wordType;

	@MpField(value = "word_name", columnType = "string", length = 50, comment = "词条名称")
	private String wordName;

	@MpField(value = "remark", columnType = "string", length = 255, nullable = true, comment = "备注")
	private String remark;

	@MpField(value = "created", columnType = "integer", comment = "创建时间")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", comment = "更新时间")
	private Integer updated;
}
