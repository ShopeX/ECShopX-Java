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
 * 仅 OpenAPI 文档；会员签到重复提交冲突信封（**真实 HTTP 409**）。
 *
 * <p>证据：{@code MemberSignInSignService} 在「当日已有记录」或 INSERT 触发
 * {@code DuplicateKeyException} 时抛 {@code ConflictException("今日已签到")}
 * （i18n {@code promotions.member_signin.already_signed_today}）；
 * {@code GlobalExceptionHandler.handleConflict} 检测到类级 {@code @DingoResponse} →
 * {@code dingoStyleErrorHttp(msg, 409)} → **HTTP 状态与 status_code 同为 409**，
 * 体为 {@code {"data":{message,status_code:409}}}（**无 code 键**）。
 */
@Schema(
		name = "PromotionsFrontSignInSignConflictEnvelope",
		description = "签到重复提交冲突信封（真实 HTTP 409，data.status_code=409）")
public class PromotionsFrontSignInSignConflictEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontSignInSignConflictDataDoc data;

	@Schema(name = "PromotionsFrontSignInSignConflictData")
	public static class PromotionsFrontSignInSignConflictDataDoc {

		@Schema(description = "错误文案，固定「今日已签到」", example = "今日已签到")
		public String message;

		@Schema(description = "状态码，固定 409（与真实 HTTP 一致）", example = "409")
		public Integer status_code;
	}
}