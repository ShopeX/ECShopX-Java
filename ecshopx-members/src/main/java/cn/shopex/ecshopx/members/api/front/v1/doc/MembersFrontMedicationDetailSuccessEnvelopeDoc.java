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
 * 仅 OpenAPI 文档；H5 用药人详情成功信封（标准 ApiResult，front MedicationPersonnelController.getDetail）。
 * 证据：{@code MedicationPersonnelDetailService.getDetail}（@Transactional readOnly）——
 * WHERE id+company_id+user_id 查无 → Resource「用药人信息不存在」嵌入 422；命中 → 12 键行（域字段直映射）。只读。
 */
@Schema(name = "MembersFrontMedicationDetailSuccessEnvelope")
public class MembersFrontMedicationDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "用药人详情（12 键）")
	public MembersFrontMedicationDetailDataDoc data;

	@Schema(name = "MembersFrontMedicationDetailData")
	public static class MembersFrontMedicationDetailDataDoc {

		@Schema(description = "记录 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "用户 ID", example = "101")
		public Long user_id;

		@Schema(description = "用药人姓名", example = "张三")
		public String user_family_name;

		@Schema(description = "身份证号", example = "310101199001011234")
		public String user_family_id_card;

		@Schema(description = "年龄", example = "30")
		public Integer user_family_age;

		@Schema(description = "性别", example = "1")
		public Integer user_family_gender;

		@Schema(description = "手机号", example = "13800000000")
		public String user_family_phone;

		@Schema(description = "与本人关系（1 本人/2..5 其他）", example = "2")
		public Integer relationship;

		@Schema(description = "是否默认（relationship=1 时 1，否则 0）", example = "0")
		public Integer is_default;

		@Schema(description = "创建时间（epoch 秒）", example = "1780848000")
		public Integer created;

		@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
		public Integer updated;
	}
}
