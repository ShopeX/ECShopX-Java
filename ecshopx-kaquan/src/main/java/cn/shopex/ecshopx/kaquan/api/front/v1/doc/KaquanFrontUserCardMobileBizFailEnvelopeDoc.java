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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 用户券获取会话/手机号失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code UserDiscountController.resolveMobileForUserDiscountContextOrThrow}——
 * claims.mobile 空白且会员表信息空/region_mobile/mobile 均空白 → ResourceException「获取优惠券失败，信息有误」
 * （MSG_GET_CARD_DETAIL_AUTH_INVALID；getUserCardList/getUserCardList/getCardDetail 共用）。
 * claims 缺失/user_id 非正/company 缺陷走「删除卡券失败，信息有误」（见 KaquanFrontUserAuthBizFailEnvelope）。
 */
@Schema(
		name = "KaquanFrontUserCardMobileBizFailEnvelope",
		description = "手机号解析失败包装信封（HTTP 200，data.status_code=422；获取优惠券失败，信息有误）")
public class KaquanFrontUserCardMobileBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontUserCardMobileBizFailDataDoc data;

	@Schema(name = "KaquanFrontUserCardMobileBizFailData")
	public static class KaquanFrontUserCardMobileBizFailDataDoc {

		@Schema(description = "错误文案，固定：获取优惠券失败，信息有误", example = "获取优惠券失败，信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}