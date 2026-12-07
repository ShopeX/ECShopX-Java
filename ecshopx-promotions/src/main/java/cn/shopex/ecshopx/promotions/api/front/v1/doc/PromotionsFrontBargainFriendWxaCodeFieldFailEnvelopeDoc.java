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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；砍价分享码**字段校验失败**信封（**HTTP 仍 200**）。
 *
 * <p>证据：方法级 {@code @DingoResponse(badRequest = DINGO_422)} +
 * {@code PromotionsFrontV1BadRequestFieldErrorsAdvice}（basePackages=promotions.api.front.v1，HIGHEST_PRECEDENCE）：
 * 带 fieldErrors 的 {@code BadRequestException} → {@code {"data":{message,errors,status_code:422}}}。
 *
 * <p>本端点唯一带字段错误的分支：{@code bargain_id} 缺失或空串 →
 * message「获取小程序码参数出错，请检查.」，errors={"bargain_id":["validation.required"]}。
 */
@Schema(
		name = "PromotionsFrontBargainFriendWxaCodeFieldFailEnvelope",
		description = "砍价分享码字段校验失败信封（HTTP 200，data.status_code=422，含 errors）")
public class PromotionsFrontBargainFriendWxaCodeFieldFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontBargainFriendWxaCodeFieldFailDataDoc data;

	@Schema(name = "PromotionsFrontBargainFriendWxaCodeFieldFailData")
	public static class PromotionsFrontBargainFriendWxaCodeFieldFailDataDoc {

		@Schema(description = "错误文案，固定「获取小程序码参数出错，请检查.」", example = "获取小程序码参数出错，请检查.")
		public String message;

		@Schema(
				description = "字段错误映射（键为字段名，值为错误码数组）；本端点恒 {\"bargain_id\":[\"validation.required\"]}",
				example = "{\"bargain_id\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}