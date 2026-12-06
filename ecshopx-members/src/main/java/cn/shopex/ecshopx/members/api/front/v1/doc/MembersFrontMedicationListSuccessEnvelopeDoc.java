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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 用药人列表成功信封（标准 ApiResult，front MedicationPersonnelController.getList）。
 * 证据：{@code MedicationPersonnelListService.getList}（readOnly）——data 恒 2 键 total_count（Long）+ list（12 键行，同详情端）；
 * 排序 is_default DESC, created DESC；**pageSize 缺失/非法/≤0 → 不分页返回全部**；page 缺失/非法 → 1（**负 page 不校验**，仅 pageSize>0 时参与 offset）。
 * 无记录 → total_count=0、list=[]。只读。
 */
@Schema(name = "MembersFrontMedicationListSuccessEnvelope")
public class MembersFrontMedicationListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（2 键）")
	public MembersFrontMedicationListDataDoc data;

	@Schema(name = "MembersFrontMedicationListData")
	public static class MembersFrontMedicationListDataDoc {

		@Schema(description = "总条数（Long）", example = "2")
		public Long total_count;

		@ArraySchema(arraySchema = @Schema(description = "用药人行数组（12 键，同详情端；is_default DESC, created DESC）"),
				schema = @Schema(implementation = MembersFrontMedicationDetailSuccessEnvelopeDoc.MembersFrontMedicationDetailDataDoc.class))
		public List<MembersFrontMedicationDetailSuccessEnvelopeDoc.MembersFrontMedicationDetailDataDoc> list;
	}
}