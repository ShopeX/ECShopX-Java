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
 * 仅 OpenAPI 文档；H5 用药人创建成功信封（标准 ApiResult，front MedicationPersonnelController.create）。
 * 证据：{@code MedicationPersonnelCreateService.create}（@Transactional）——查重/关系/年龄校验通过后 INSERT，
 * 恒返回 {success:true}；失败一律 ResourceException 嵌入 422（见 MembersFrontMedicationCreateBizFailEnvelope）。
 */
@Schema(name = "MembersFrontMedicationCreateSuccessEnvelope")
public class MembersFrontMedicationCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果")
	public MembersFrontMedicationCreateDataDoc data;

	@Schema(name = "MembersFrontMedicationCreateData")
	public static class MembersFrontMedicationCreateDataDoc {

		@Schema(description = "恒 true（失败走嵌入 422）", example = "true")
		public Boolean success;
	}
}