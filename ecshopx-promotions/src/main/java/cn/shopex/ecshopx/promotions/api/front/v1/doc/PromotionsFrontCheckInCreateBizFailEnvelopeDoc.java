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
 * 仅 OpenAPI 文档；签到业务失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案（i18n，默认 zh_CN）：
 * <ul>
 *   <li>您已签到，无需重复操作 —— 同 company_id+user_id+create_time 已有记录</li>
 *   <li>签到失败，请稍后重试 —— INSERT 后回读缺失（事务回滚）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontCheckInCreateBizFailEnvelope",
		description = "签到业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontCheckInCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontCheckInCreateBizFailDataDoc data;

	@Schema(name = "PromotionsFrontCheckInCreateBizFailData")
	public static class PromotionsFrontCheckInCreateBizFailDataDoc {

		@Schema(description = "错误文案（您已签到，无需重复操作 / 签到失败，请稍后重试）", example = "您已签到，无需重复操作")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}