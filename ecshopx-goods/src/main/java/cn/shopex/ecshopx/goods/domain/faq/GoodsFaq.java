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
		value = "goods_faq",
		comment = "商品FAQ",
		indexes = {
			@MpIndex(
					name = "ix_goods_faq_company_status_id",
					columns = {"company_id", "status", "id"})
		})
public class GoodsFaq {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "FAQ ID")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "question", columnType = "string", length = 255, comment = "问题")
	private String question;

	@MpField(value = "answer", columnType = "text", comment = "回答")
	private String answer;

	@MpField(
			value = "status",
			columnType = "smallint",
			comment = "状态：0未发布，1已发布，2已下架",
			defaultValue = "0")
	private Integer status;

	@MpField(value = "created", columnType = "integer", comment = "创建时间(秒)")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", nullable = true, comment = "更新时间(秒)")
	private Integer updated;
}
