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
 * 仅 OpenAPI 文档；H5 添加发票业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MembersController.createInvoice / normalizeNonNullIsDef）：
 * 请选择抬头类型；请填写发票抬头；请填写正确的手机号（corporate telephone 缺失，无格式校验）；
 * 请填写税号；请填写详细地址；请填写银行；请填写银行账号；默认地址开启错误（is_def 非 0/1 形态）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontInvoiceCreateBizFailEnvelope",
		description = "添加发票业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontInvoiceCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontInvoiceCreateBizFailDataDoc data;

	@Schema(name = "MembersFrontInvoiceCreateBizFailData")
	public static class MembersFrontInvoiceCreateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 8 条）", example = "请选择抬头类型")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
