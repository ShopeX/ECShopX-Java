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
 * 仅 OpenAPI 文档；创建卡券包参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code CardPackageCreateService} BadRequestException（无 fieldErrors）——券包标题必填且最多10字 / 券包描述最多20字 /
 * 卡券包内容必传 / 限领次数必需大于0 / 参数错误（内容元素非对象或 card_id/give_num 缺失非法）；
 * 本控制器不在专属 Advice 范围，经 {@code GlobalExceptionHandler} 类级 @DingoResponse(badRequest=DINGO_422)
 * → {"data":{message,status_code:422}}（**无 errors 键**）。
 */
@Schema(
		name = "PackageCreateValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422；全局 Dingo DINGO_422；无 errors 键）")
public class PackageCreateValidationFailDoc {

	@Schema(description = "错误详情")
	public PackageCreateValidationFailDataDoc data;

	@Schema(name = "PackageCreateValidationFailData")
	public static class PackageCreateValidationFailDataDoc {

		@Schema(
				description = "错误文案：券包标题必填且最多10字 / 券包描述最多20字 / 卡券包内容必传 / 限领次数必需大于0 / 参数错误",
				example = "卡券包内容必传")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}