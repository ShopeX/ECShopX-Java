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
 * 仅 OpenAPI 文档；H5 修改发票成功信封（标准 ApiResult，front MembersController.updateInvoice）。
 * 证据：{@code MemberInvoiceUpdateService.updateInvoice}——事务内更新后 selectById 重读 →
 * data=更新后发票行 13 键（复用 MembersFrontInvoiceRow，toRow 同构）。
 * 副作用：members_invoices 更新（updated=now）；置默认时先清全部默认（含本行）。
 */
@Schema(name = "MembersFrontInvoiceUpdateSuccessEnvelope")
public class MembersFrontInvoiceUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后发票行（恒 13 键，重读 DB）")
	public MembersFrontInvoiceCreateSuccessEnvelopeDoc.MembersFrontInvoiceRowDoc data;
}
