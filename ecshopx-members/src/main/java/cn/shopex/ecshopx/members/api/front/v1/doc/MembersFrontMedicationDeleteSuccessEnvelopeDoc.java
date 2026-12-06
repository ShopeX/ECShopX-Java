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
 * 仅 OpenAPI 文档；H5 用药人删除成功信封（标准 ApiResult，front MedicationPersonnelController.deleteMedicationPersonnel）。
 * 证据：成功恒 data={success:true}；**id 非 Long 字面量亦直接返回 success:true（不执行删除，源码软跳过）**；
 * 删除按 id+company_id+user_id 三条件 DELETE（无匹配删 0 行仍 success:true）。
 */
@Schema(name = "MembersFrontMedicationDeleteSuccessEnvelope")
public class MembersFrontMedicationDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public MembersFrontMedicationDeleteDataDoc data;

	@Schema(name = "MembersFrontMedicationDeleteData")
	public static class MembersFrontMedicationDeleteDataDoc {

		@Schema(description = "恒 true（含 id 非 Long 软跳过/删 0 行；参数缺失/≤0 走嵌入 400）", example = "true")
		public Boolean success;
	}
}