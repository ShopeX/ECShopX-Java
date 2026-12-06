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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 删除发票业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException 携带 fieldErrors → {"data":{message,status_code:422,errors}}，无 code/msg 键）。
 * 唯一文案 删除发票信息出错.（MembersController.deleteInvoice）；errors 恒 invoices_id 一键，值三形态：
 * [invoices id 不能为空。]（path trim 空白）/ [invoices id 必须大于等于 1。]（可解析但 <1）/
 * [invoices id 必须是整数。]（非数字/其他非法形态）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontInvoiceDeleteBizFailEnvelope",
		description = "删除发票业务失败信封（HTTP 200，data.status_code=422，errors 恒 invoices_id）")
public class MembersFrontInvoiceDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontInvoiceDeleteBizFailDataDoc data;

	@Schema(name = "MembersFrontInvoiceDeleteBizFailData")
	public static class MembersFrontInvoiceDeleteBizFailDataDoc {

		@Schema(description = "错误文案，固定 删除发票信息出错.", example = "删除发票信息出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(description = "字段错误（恒 invoices_id 一键）")
		public MembersFrontInvoiceDeleteFieldErrorsDoc errors;
	}

	@Schema(name = "MembersFrontInvoiceDeleteFieldErrors",
			description = "字段错误映射（运行期 Map<String,List<String>>，本端点键集恒 {invoices_id}）")
	public static class MembersFrontInvoiceDeleteFieldErrorsDoc {

		@Schema(description = "invoices_id 校验错误（三形态：invoices id 不能为空。/ invoices id 必须大于等于 1。/ invoices id 必须是整数。）",
				example = "[\"invoices id 必须是整数。\"]")
		public List<String> invoices_id;
	}
}
