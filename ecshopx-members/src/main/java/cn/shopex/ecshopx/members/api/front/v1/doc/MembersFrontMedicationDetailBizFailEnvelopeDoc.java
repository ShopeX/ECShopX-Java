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
 * 仅 OpenAPI 文档；H5 用药人详情查无包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code parseDetailIdOrBadRequest}——id **非 Long 字面量 → Resource「用药人信息不存在」**（区别缺失/空白/≤0 走 BadRequest 400）；
 * {@code MedicationPersonnelDetailService.getDetail}——记录查无/非本人 → 同文案。
 */
@Schema(name = "MembersFrontMedicationDetailBizFailEnvelope", description = "用药人详情查无（HTTP 200，data.status_code=422）")
public class MembersFrontMedicationDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMedicationDetailBizFailDataDoc data;

	@Schema(name = "MembersFrontMedicationDetailBizFailData")
	public static class MembersFrontMedicationDetailBizFailDataDoc {

		@Schema(description = "错误文案，固定：用药人信息不存在", example = "用药人信息不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
