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
 * 仅 OpenAPI 文档；会员签到提醒开关失败信封（**HTTP 仍 200**）。
 *
 * <p>两类来源，形状不同：
 * <ul>
 *   <li>**业务失败（422）**：开启提醒但未授权订阅 → {@code BadRequestException("请先授权订阅消息后再开启提醒")}，
 *       经 promotions front advice 按类级 DINGO_422 → {@code {"data":{message,status_code:422}}}（无 errors）</li>
 *   <li>**请求体缺失（400，标准 ApiResult）**：{@code @FlexibleBody} 未设 required=false，
 *       空体/空 form → {@code BadRequestException("请求体不能为空")}，
 *       由 {@code GlobalExceptionHandler} 之前的参数解析阶段抛出并被 advice 按 DINGO_422 包装；
 *       非法 JSON（required=true）→ {@code HttpMessageNotReadableException} →
 *       **真实 HTTP 400 标准 ApiResult「请求体格式错误」**（见该操作的 400 响应）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontSignInReminderSaveFailEnvelope",
		description = "提醒开关业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontSignInReminderSaveFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontSignInReminderSaveFailDataDoc data;

	@Schema(name = "PromotionsFrontSignInReminderSaveFailData")
	public static class PromotionsFrontSignInReminderSaveFailDataDoc {

		@Schema(
				description = "错误文案（请先授权订阅消息后再开启提醒 / 请求体不能为空）",
				example = "请先授权订阅消息后再开启提醒")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}