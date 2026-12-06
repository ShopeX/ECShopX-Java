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
 * 仅 OpenAPI 文档；H5 用药人更新失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code MedicationPersonnelController.update} id 缺失/非法 → 「缺少参数」（Resource 通道）；
 * {@code MedicationPersonnelUpdateService.update}——不存在该用药人 / 不能重复添加同一个用药人 /
 * 与本人关系类型错误 / 已存在关系为“本人”的用药人，请修改“与本人关系”或用药人信息 / 不支持添加6岁以下用药人 / 未查询到更新数据。
 * **6 字段格式校验走 BadRequest 嵌入 400**（复用 MembersFrontMedicationParam400Envelope，文案同 create 字段文案）。
 */
@Schema(
		name = "MembersFrontMedicationUpdateBizFailEnvelope",
		description = "用药人更新失败包装信封（HTTP 200，data.status_code=422）")
public class MembersFrontMedicationUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMedicationUpdateBizFailDataDoc data;

	@Schema(name = "MembersFrontMedicationUpdateBizFailData")
	public static class MembersFrontMedicationUpdateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "不存在该用药人")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}