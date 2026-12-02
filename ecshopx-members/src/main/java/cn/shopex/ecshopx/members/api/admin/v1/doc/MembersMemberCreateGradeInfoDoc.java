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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；新增会员响应 gradeInfo（shaped，9 键）。
 * 证据：{@code AdminMemberCreateMemberService.shapeGradeInfoForCreateMember}（:480-500）：
 * 从 loadGradeInfo 挑选 grade_id/company_id/grade_name/default_grade/background_pic_url/promotion_condition/privileges/description/grade_background；
 * promotion_condition 归一为数组（parsePromotionConditionForGrade），privileges 归一为对象（parsePrivilegesObject）；
 * 等级查无 → {}（空对象）。
 */
@Schema(name = "MembersMemberCreateGradeInfo", description = "新增会员等级信息（9 键；查无 → {}）")
public class MembersMemberCreateGradeInfoDoc {

	@Schema(description = "等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "公司 ID（字符串）", example = "1")
	public String company_id;

	@Schema(description = "等级名", example = "普通会员")
	public String grade_name;

	@Schema(description = "是否默认等级（boolean）", example = "true")
	public Boolean default_grade;

	@Schema(description = "背景图 URL", example = "")
	public String background_pic_url;

	@Schema(description = "升级条件（归一为数组；空/非法 → []）")
	public List<Object> promotion_condition;

	@Schema(description = "权益（归一为对象；空/非法 → {}）")
	public Object privileges;

	@Schema(description = "描述", example = "")
	public String description;

	@Schema(description = "等级背景", example = "")
	public String grade_background;
}