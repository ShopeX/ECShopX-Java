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
 * 仅 OpenAPI 文档；H5 用药人创建失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（controller 校验 + MedicationPersonnelCreateService）固定文案：
 * 请填写正确的用药人姓名 / 请填写正确的用药人身份证号 / 请填写正确的用药人年龄 / 请填写正确的用药人性别 /
 * 请填写正确的手机号 / 请选择正确的与本人关系 / 不能重复添加同一个用药人 / 与本人关系类型错误 /
 * 已存在关系为“本人”的用药人，请修改“与本人关系”或用药人信息 / 不支持添加6岁以下用药人。
 */
@Schema(
		name = "MembersFrontMedicationCreateBizFailEnvelope",
		description = "用药人创建失败包装信封（HTTP 200，data.status_code=422）")
public class MembersFrontMedicationCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMedicationCreateBizFailDataDoc data;

	@Schema(name = "MembersFrontMedicationCreateBizFailData")
	public static class MembersFrontMedicationCreateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "不能重复添加同一个用药人")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}