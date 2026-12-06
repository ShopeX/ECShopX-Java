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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 用药人参数失败包装信封（**HTTP 仍 200**，类级 DINGO_400 → 嵌入 400，无 code/errors 键）。
 * 证据：{@code MedicationPersonnelController.deleteMedicationPersonnel}——id 缺失/空白/≤0
 * → BadRequestException("缺少参数") → GlobalExceptionHandler DINGO_400（无嵌入码 → 400）。
 * 本 Controller 其余端点（create 走 Resource 422；update 走 BadRequest 400）复用本信封或各自专属信封。
 */
@Schema(
		name = "MembersFrontMedicationParam400Envelope",
		description = "用药人参数失败包装信封（HTTP 200，data.status_code=400）")
public class MembersFrontMedicationParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMedicationParam400DataDoc data;

	@Schema(name = "MembersFrontMedicationParam400Data")
	public static class MembersFrontMedicationParam400DataDoc {

		@Schema(description = "错误文案（delete：缺少参数）", example = "缺少参数")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}