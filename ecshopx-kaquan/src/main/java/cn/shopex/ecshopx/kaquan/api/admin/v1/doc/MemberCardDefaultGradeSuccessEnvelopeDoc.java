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
 * 仅 OpenAPI 文档；获取会员卡默认等级成功信封（标准 ApiResult，MemberCardController.getDefaultGrade，命中行）。
 * data 为 {@code MemberCardGradeQueryService.getDefaultGradeData} 8 固定键
 * （company_id + default_grade=true LIMIT 1）；promotion_condition/privileges 为库 JSON 列解析值
 * （null/空白 → []，非法 JSON → null）。**无默认等级行时 data=[]（空数组）**，见 Empty 信封。只读。
 */
@Schema(name = "MemberCardDefaultGradeSuccessEnvelope")
public class MemberCardDefaultGradeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "默认等级行（8 固定键）")
	public MemberCardDefaultGradeRowDoc data;

	@Schema(name = "MemberCardDefaultGradeRow")
	public static class MemberCardDefaultGradeRowDoc {

		@Schema(description = "等级 ID", example = "1")
		public Long grade_id;

		@Schema(description = "公司 ID（库内字符串形态）", example = "38")
		public String company_id;

		@Schema(description = "等级名称", example = "普通会员")
		public String grade_name;

		@Schema(description = "是否默认等级（命中行恒 true）", example = "true")
		public Boolean default_grade;

		@Schema(description = "等级背景图（可为 null）", nullable = true)
		public String background_pic_url;

		@Schema(description = "升级条件（库 JSON 列解析；null/空白 → []，非法 JSON → null）", example = "[]")
		public Object promotion_condition;

		@Schema(description = "等级权益（库 JSON 列解析；null/空白 → []，非法 JSON → null）", example = "[]")
		public Object privileges;

		@Schema(description = "等级描述（可为 null）", nullable = true)
		public String description;
	}
}