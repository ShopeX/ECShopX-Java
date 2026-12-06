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
 * 仅 OpenAPI 文档；H5 修改发票业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MembersController.updateInvoice / parseInvoiceIdForUpdate / MemberInvoiceUpdateService）：
 * 缺少发票信息id（path null/空白/小数/<1/非数字/溢出，BigDecimal 整数校验）；
 * 请选择抬头类型；请填写发票抬头；请填写正确的手机号；请填写税号；请填写详细地址；请填写银行；请填写银行账号；
 * 默认地址开启错误（is_def 非 0/1 形态）；未查询到更新数据（行不存在/更新 0 行/重读为空）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontInvoiceUpdateBizFailEnvelope",
		description = "修改发票业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontInvoiceUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontInvoiceUpdateBizFailDataDoc data;

	@Schema(name = "MembersFrontInvoiceUpdateBizFailData")
	public static class MembersFrontInvoiceUpdateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 10 条）", example = "未查询到更新数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
