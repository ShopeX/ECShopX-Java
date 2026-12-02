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
 * 仅 OpenAPI 文档；主动延期付费会员参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：BadRequestException（无 fieldErrors）——user_id 无效（null/非 Long）/ vipGradeAddDay 格式错误（null/空白/非法 JSON/非数组对象/序列化失败）/
 * vip_grade_id 超出允许范围（超 int）；本控制器不在专属 Advice 范围，经 {@code GlobalExceptionHandler}
 * 类级 @DingoResponse(badRequest=DINGO_422) → {"data":{message,status_code:422}}（**无 errors 键**）。
 */
@Schema(
		name = "VipGradeActiveDelayValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422；全局 Dingo DINGO_422；无 errors 键）")
public class VipGradeActiveDelayValidationFailDoc {

	@Schema(description = "错误详情")
	public VipGradeActiveDelayValidationFailDataDoc data;

	@Schema(name = "VipGradeActiveDelayValidationFailData")
	public static class VipGradeActiveDelayValidationFailDataDoc {

		@Schema(
				description = "错误文案：user_id 无效 / vipGradeAddDay 格式错误 / vip_grade_id 超出允许范围",
				example = "vipGradeAddDay 格式错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}