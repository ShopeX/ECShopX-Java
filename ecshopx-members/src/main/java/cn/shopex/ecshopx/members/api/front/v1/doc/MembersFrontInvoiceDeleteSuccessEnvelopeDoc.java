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
 * 仅 OpenAPI 文档；H5 删除发票成功信封（标准 ApiResult，front MembersController.deleteInvoice）。
 * 证据：{@code MemberInvoiceDeleteService.deleteInvoice}——按 invoices_id+company_id+user_id 删除
 * members_invoices（幂等，0 行命中不报错）。data 恒 2 键 status=true（Boolean）+ invoices_id（**String，path 原串**）。
 * 副作用：members_invoices 删除；无异步/第三方。
 */
@Schema(name = "MembersFrontInvoiceDeleteSuccessEnvelope")
public class MembersFrontInvoiceDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 2 键）")
	public MembersFrontInvoiceDeleteDataDoc data;

	@Schema(name = "MembersFrontInvoiceDeleteData")
	public static class MembersFrontInvoiceDeleteDataDoc {

		@Schema(description = "恒 true（幂等删除，无记录也返回 true）", example = "true")
		public Boolean status;

		@Schema(description = "发票 ID（**String，请求 path trim 后原串**）", example = "1")
		public String invoices_id;
	}
}
