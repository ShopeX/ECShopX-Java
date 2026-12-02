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
 * 仅 OpenAPI 文档；获取会员卡购买记录 user_id 校验失败包装信封（**HTTP 仍 200**）。
 * 证据：user_id 非空但非 Long → BadRequestException("user_id 无效")（无 fieldErrors）；
 * 本控制器不在专属 Advice 范围，经 {@code GlobalExceptionHandler} 类级 @DingoResponse(badRequest=DINGO_422)
 * → {"data":{message,status_code:422}}（**无 errors 键**）。
 */
@Schema(
		name = "VipGradeOrderListValidationFail",
		description = "user_id 校验失败包装信封（HTTP 200，data.status_code=422；全局 Dingo DINGO_422；无 errors 键）")
public class VipGradeOrderListValidationFailDoc {

	@Schema(description = "错误详情")
	public VipGradeOrderListValidationFailDataDoc data;

	@Schema(name = "VipGradeOrderListValidationFailData")
	public static class VipGradeOrderListValidationFailDataDoc {

		@Schema(description = "错误文案，固定：user_id 无效", example = "user_id 无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}