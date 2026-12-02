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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存一洽配置业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-im 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse(badRequest=DINGO_FIXED) 分支：
 * BadRequestException → dingoStyleError(message, 422)（固定 422，忽略嵌入码）→ {"data":{message,status_code:422}}（无真实 400/422）。
 * 本端点可达文案：一洽客服链接地址必填（echat_url null/空白）。
 * 「开启状态必填」不可达（normalizeIsOpen 恒返回非空 "true"/"false"）。公司未激活走 Forbidden 包装 403（见 ImEchatGetForbiddenEnvelope）。
 * 不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "ImEchatSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 DINGO_FIXED）")
public class ImEchatSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ImEchatSaveBizFailDataDoc data;

	@Schema(name = "ImEchatSaveBizFailData")
	public static class ImEchatSaveBizFailDataDoc {

		@Schema(description = "错误文案：一洽客服链接地址必填", example = "一洽客服链接地址必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}