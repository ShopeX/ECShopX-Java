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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 发票行成功信封（标准 ApiResult，front MembersController.createInvoice；
 * 更新/详情端点同构复用 {@code MemberInvoiceResponseMaps.toRow}）。
 * data 恒 13 键发票行；is_def 输出 Integer 0/1（DB Boolean 转换）。
 * 副作用（添加）：members_invoices 插入；首张强制默认/置默认时旧默认清 0（事务内）。
 */
@Schema(name = "MembersFrontInvoiceCreateSuccessEnvelope")
public class MembersFrontInvoiceCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发票行（恒 13 键）")
	public MembersFrontInvoiceRowDoc data;

	@Schema(name = "MembersFrontInvoiceRow", description = "发票行（toRow 恒 13 键；is_def 输出 0/1 Integer）")
	public static class MembersFrontInvoiceRowDoc {

		@Schema(description = "发票 ID", example = "1")
		public Long invoices_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "会员 user_id", example = "99")
		public Long user_id;

		@Schema(description = "抬头类型（personal/corporate）", example = "personal")
		public String invoices_type;

		@Schema(description = "发票抬头", example = "张三")
		public String name;

		@Schema(description = "电话（可 null）", nullable = true, example = "13800000000")
		public String telephone;

		@Schema(description = "税号（可 null）", nullable = true)
		public String tax_number;

		@Schema(description = "详细地址（可 null）", nullable = true)
		public String business_address;

		@Schema(description = "开户银行（可 null）", nullable = true)
		public String bank;

		@Schema(description = "银行账号（可 null）", nullable = true)
		public String bank_account;

		@Schema(description = "是否默认（**Integer 0/1**，DB Boolean 转换）", example = "1")
		public Integer is_def;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated;
	}
}
