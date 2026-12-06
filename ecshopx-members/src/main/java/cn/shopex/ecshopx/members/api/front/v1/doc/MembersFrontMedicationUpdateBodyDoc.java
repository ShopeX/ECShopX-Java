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
 * 仅 OpenAPI 文档；H5 用药人更新入参（front MedicationPersonnelController.update，@FlexibleBody Map 仅 body）。
 * 证据：id 走 Resource（嵌入 422 缺少参数）；**6 字段校验走 BadRequest（类级 DINGO_400 → 嵌入 400）**——与 create 端点全 422 不同。
 * 服务端校验仍 Resource 422：不存在该用药人 / 不能重复添加同一个用药人（他人）/ 与本人关系类型错误 / 本人被他人占用 / 不支持添加6岁以下用药人 / 未查询到更新数据（UPDATE 行数≠1）。
 */
@Schema(name = "MembersFrontMedicationUpdateBody", description = "用药人更新入参（id + 6 必填键）")
public class MembersFrontMedicationUpdateBodyDoc {

	@Schema(description = "用药人记录 ID（必填 Long；缺失/空白/非 Long → **嵌入 422 缺少参数**（Resource 通道，区别字段校验 400）；查无/非本人 → 422 不存在该用药人）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Long id;


	@Schema(description = "用药人姓名（必填；trim 非空 → 否则 **嵌入 400** 请填写正确的用药人姓名）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String user_family_name;

	@Schema(description = "身份证号（必填；同 user 下唯一（他人记录重复 → 422 不能重复添加同一个用药人）；空白 → 嵌入 400）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "310101199001011234")
	public String user_family_id_card;

	@Schema(description = "年龄（必填非负 Int，非法 → 嵌入 400；**<6 → 422 不支持添加6岁以下用药人**）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "30")
	public Integer user_family_age;

	@Schema(description = "性别（必填；Number/数字串解析 Int；非法 → 嵌入 400）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Integer user_family_gender;

	@Schema(description = "手机号（必填；^1[3456789][0-9]{9}$，否则 **嵌入 400** 请填写正确的手机号）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13800000000")
	public String user_family_phone;

	@Schema(description = "与本人关系（必填 Int，非法 → 嵌入 400；∈ 1..5 越界 → 422 与本人关系类型错误；1=本人（他人占用 → 422；置 is_default=1，**非 1 不回写 is_default**））",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
	public Integer relationship;
}