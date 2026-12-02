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
 * 仅 OpenAPI 文档；校验卡券包等级限制参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：控制器 BadRequestException（无 fieldErrors）——卡券包ID列表必填（package_id_list 非数组/空/元素非法）/
 * 卡券包ID必填（set_type 非 grade/vip_grade）/ 等级ID必填（grade_id 缺失/非法/＜1）；
 * 本控制器不在专属 Advice 范围，经 {@code GlobalExceptionHandler} 类级 @DingoResponse(badRequest=DINGO_422)
 * → {"data":{message,status_code:422}}（**无 errors 键**）。
 */
@Schema(
		name = "PackageCheckGradeLimitValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422；全局 Dingo DINGO_422；无 errors 键）")
public class PackageCheckGradeLimitValidationFailDoc {

	@Schema(description = "错误详情")
	public PackageCheckGradeLimitValidationFailDataDoc data;

	@Schema(name = "PackageCheckGradeLimitValidationFailData")
	public static class PackageCheckGradeLimitValidationFailDataDoc {

		@Schema(description = "错误文案：卡券包ID列表必填 / 卡券包ID必填（set_type 非法）/ 等级ID必填", example = "卡券包ID列表必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}