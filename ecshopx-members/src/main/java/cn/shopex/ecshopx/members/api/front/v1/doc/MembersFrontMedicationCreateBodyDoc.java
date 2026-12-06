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
 * 仅 OpenAPI 文档；H5 用药人创建入参（front MedicationPersonnelController.create，@FlexibleBody Map 仅 body）。
 * 证据：6 键全部必填（Resource → 嵌入 422）：user_family_name/user_family_id_card trim 非空；
 * user_family_age 非负 Int（0..Int.MAX，服务端另校验 ≥6）；user_family_gender Number/数字串；
 * user_family_phone 大陆手机号正则 ^1[3456789][0-9]{9}$；relationship Int ∈ {1,2,3,4,5}（1=本人，服务端置 is_default=1）。
 */
@Schema(name = "MembersFrontMedicationCreateBody", description = "用药人创建入参（6 必填键）")
public class MembersFrontMedicationCreateBodyDoc {

	@Schema(description = "用药人姓名（必填；trim 非空 → 否则 422 请填写正确的用药人姓名）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String user_family_name;

	@Schema(description = "身份证号（必填；同 user 下唯一，重复 → 422 不能重复添加同一个用药人）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "310101199001011234")
	public String user_family_id_card;

	@Schema(description = "年龄（必填非负 Int；**<6 → 422 不支持添加6岁以下用药人**）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "30")
	public Integer user_family_age;

	@Schema(description = "性别（必填；Number/数字串解析 Int）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Integer user_family_gender;

	@Schema(description = "手机号（必填；^1[3456789][0-9]{9}$，否则 422 请填写正确的手机号）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13800000000")
	public String user_family_phone;

	@Schema(description = "与本人关系（必填 Int ∈ 1..5；1=本人（唯一，重复 → 422；置 is_default=1）；越界 → 422 与本人关系类型错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
	public Integer relationship;
}