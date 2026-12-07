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
 * 仅 OpenAPI 文档；会员签到月记录参数失败信封（**HTTP 仍 200**）。
 *
 * <p>证据：{@code MemberSignInQueryService.parseMonth} 对空/非 yyyy-MM 抛
 * {@code BadRequestException}（i18n {@code promotions.member_signin.records_month_invalid}，
 * 缺省中文「月份参数无效」）；promotions front advice 按类级 {@code badRequest = DINGO_422}
 * 产出 {@code {"data":{message,status_code:422}}}（无 fieldErrors，故无 errors 键）。
 */
@Schema(
		name = "PromotionsFrontSignInRecordsMonthFailEnvelope",
		description = "会员签到月记录参数失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontSignInRecordsMonthFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontSignInRecordsMonthFailDataDoc data;

	@Schema(name = "PromotionsFrontSignInRecordsMonthFailData")
	public static class PromotionsFrontSignInRecordsMonthFailDataDoc {

		@Schema(description = "错误文案，固定「月份参数无效」", example = "月份参数无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}