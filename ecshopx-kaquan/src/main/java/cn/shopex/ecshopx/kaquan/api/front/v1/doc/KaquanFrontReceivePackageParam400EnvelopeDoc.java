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
 * 仅 OpenAPI 文档；H5 领取券包 package_id 非法包装信封（**HTTP 仍 200**，类级 DINGO_400 → 嵌入 400，无 code/errors 键）。
 * 证据：{@code UserDiscountController.receivesPackage}——package_id 存在但宽松 Long ≤0（非整数/0/负数）
 * → BadRequestException("卡券包ID必须为大于0的整数") → GlobalExceptionHandler DINGO_400（无嵌入码 → 400）。
 */
@Schema(
		name = "KaquanFrontReceivePackageParam400Envelope",
		description = "package_id 非法包装信封（HTTP 200，data.status_code=400）")
public class KaquanFrontReceivePackageParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontReceivePackageParam400DataDoc data;

	@Schema(name = "KaquanFrontReceivePackageParam400Data")
	public static class KaquanFrontReceivePackageParam400DataDoc {

		@Schema(description = "错误文案，固定：卡券包ID必须为大于0的整数", example = "卡券包ID必须为大于0的整数")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}