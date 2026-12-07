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
 * 仅 OpenAPI 文档；抽奖结果查询**参数失败**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>唯一可证文案：**requestId 缺失或格式不正确**（i18n {@code promotions.turntable.request_id_invalid}），
 * 三种触发：
 * <ul>
 *   <li>requestId 与 recordId **都**缺失/空白</li>
 *   <li>recordId 非空白但**非 long**（此时直接抛出，不再回退 requestId）</li>
 *   <li>recordId 未命中且回退 requestId 时，其 trim 后长度 &gt;64</li>
 * </ul>
 *
 * <p>**注意**：查无记录走 {@code ResourceException} → 嵌入 **422**「错误，活动不存在或id错误」，
 * 见 {@code PromotionsFrontTurntableJoinBizFailEnvelope}。
 */
@Schema(
		name = "PromotionsFrontTurntableResultParamFailEnvelope",
		description = "抽奖结果查询参数失败信封（HTTP 200，data.status_code=400）")
public class PromotionsFrontTurntableResultParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontTurntableResultParamFailDataDoc data;

	@Schema(name = "PromotionsFrontTurntableResultParamFailData")
	public static class PromotionsFrontTurntableResultParamFailDataDoc {

		@Schema(description = "错误文案，固定「requestId 缺失或格式不正确」", example = "requestId 缺失或格式不正确")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}