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

/**
 * 仅 OpenAPI 文档；会员签到订阅回写失败信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_422}
 * + promotions front advice → {@code {"data":{message,status_code:422}}}，无 errors）。
 *
 * <p>可证文案：
 * <ul>
 *   <li>缺少订阅消息模板ID —— accepted 判定为 true 但 template_id 空白（i18n
 *       {@code promotions.member_signin.reminder_template_id_required}）</li>
 *   <li>请求体不能为空 —— {@code @FlexibleBody} required=true 且 JSON CT 下空体 / 非 JSON CT 下空 form</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontSignInSubscribeCallbackFailEnvelope",
		description = "订阅回写失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontSignInSubscribeCallbackFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontSignInSubscribeCallbackFailDataDoc data;

	@Schema(name = "PromotionsFrontSignInSubscribeCallbackFailData")
	public static class PromotionsFrontSignInSubscribeCallbackFailDataDoc {

		@Schema(description = "错误文案（缺少订阅消息模板ID / 请求体不能为空）", example = "缺少订阅消息模板ID")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}