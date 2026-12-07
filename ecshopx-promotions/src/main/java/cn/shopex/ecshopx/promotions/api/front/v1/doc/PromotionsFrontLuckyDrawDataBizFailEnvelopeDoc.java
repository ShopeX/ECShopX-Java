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
 * 仅 OpenAPI 文档；大转盘活动数据业务失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>唯一可证文案：**错误，活动不存在或id错误**（稳定码 ACTIVITY_NOT_FOUND 的 i18n）——
 * 解析后的 company_id ≤0（claims 与积分账户都拿不到公司），或按 id+company_id 查不到活动行。
 */
@Schema(
		name = "PromotionsFrontLuckyDrawDataBizFailEnvelope",
		description = "大转盘活动数据业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontLuckyDrawDataBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontLuckyDrawDataBizFailDataDoc data;

	@Schema(name = "PromotionsFrontLuckyDrawDataBizFailData")
	public static class PromotionsFrontLuckyDrawDataBizFailDataDoc {

		@Schema(description = "错误文案，固定「错误，活动不存在或id错误」", example = "错误，活动不存在或id错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}