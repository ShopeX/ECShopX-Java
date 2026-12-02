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
 * 仅 OpenAPI 文档；保存 im 配置业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-im 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse(badRequest=DINGO_FIXED) 分支：
 * BadRequestException → dingoStyleError(message, 422)（固定 422，忽略嵌入码）→ {"data":{message,status_code:422}}（无真实 400/422）。
 * 文案：客服渠道必填（channel 缺失/空白/非 single・multi）；客服链接必填（channel=single 且 common 缺失/空白）；
 * 是否开启店铺独立客服必填（is_distributor_open 键缺失/null/空白）。
 * 公司未激活走 Forbidden 包装 403（见 ImMeiqiaGetForbiddenEnvelope）。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "ImMeiqiaSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 DINGO_FIXED）")
public class ImMeiqiaSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ImMeiqiaSaveBizFailDataDoc data;

	@Schema(name = "ImMeiqiaSaveBizFailData")
	public static class ImMeiqiaSaveBizFailDataDoc {

		@Schema(
				description = "错误文案：客服渠道必填 / 客服链接必填 / 是否开启店铺独立客服必填",
				example = "客服渠道必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}