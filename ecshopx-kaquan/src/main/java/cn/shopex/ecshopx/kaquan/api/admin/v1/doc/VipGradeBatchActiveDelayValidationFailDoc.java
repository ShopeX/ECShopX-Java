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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量主动延期付费会员参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：BadRequestException（无 fieldErrors）——vip_grade_id 无效（null/非 Long）/ 延期天数无效（null/非整数/≤0）/
 * users 格式错误（序列化失败/行 user_id 缺失非法）；本控制器不在专属 Advice 范围，经 {@code GlobalExceptionHandler}
 * 类级 @DingoResponse(badRequest=DINGO_422) → {"data":{message,status_code:422}}（**无 errors 键**）。
 */
@Schema(
		name = "VipGradeBatchActiveDelayValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422；全局 Dingo DINGO_422；无 errors 键）")
public class VipGradeBatchActiveDelayValidationFailDoc {

	@Schema(description = "错误详情")
	public VipGradeBatchActiveDelayValidationFailDataDoc data;

	@Schema(name = "VipGradeBatchActiveDelayValidationFailData")
	public static class VipGradeBatchActiveDelayValidationFailDataDoc {

		@Schema(description = "错误文案：vip_grade_id 无效 / 延期天数无效 / users 格式错误", example = "延期天数无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}