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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 重发发票邮箱请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：UserInvoiceController.resendInvoiceEmail → readAuthIds（claims company_id/user_id 缺失/非数字 → 422 参数错误）→
 * UserInvoiceResendEmailService.resendInvoiceEmail。
 * 读取 2 用户键：confirm_email（键必填；空白/InternetAddress 校验失败 → 422 邮箱格式不正确）、
 * id（发票申请 ID；非 Long/查无〔id+user_id+company_id **本人限定**〕→ 422 重发发票失败）。
 * 校验失败文案走 MessageSource i18n（缺省简体中文兜底文案）。
 */
@Schema(name = "OrdersFrontInvoiceResendBody", description = "重发发票邮箱入参（confirm_email/id 均必填；query/body 等价合并，body 优先）")
public class OrdersFrontInvoiceResendBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "确认邮箱（**键必填**；缺失 → 嵌入 422 请输入电子邮箱；trim 空白/InternetAddress 校验失败 → 422 邮箱格式不正确；"
					+ "与发票行 email 不一致时先更新行 email 并记日志再发送）",
			example = "user@example.com")
	public Object confirm_email;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票申请自增 ID（**必填**；非 Long/查无（id+user_id+company_id 本人限定）→ 422 重发发票失败；"
					+ "行 invoice_file_url 空白/\"0\"（未开票）→ 422 重发发票失败）",
			example = "1")
	public Object id;
}