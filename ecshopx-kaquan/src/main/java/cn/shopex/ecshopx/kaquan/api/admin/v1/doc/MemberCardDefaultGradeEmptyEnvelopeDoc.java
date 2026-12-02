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
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取会员卡默认等级**无记录**信封（标准 ApiResult，MemberCardController.getDefaultGrade）。
 * 证据：{@code MemberCardGradeQueryService.getDefaultGradeData} 查无 default_grade=true 行 → Collections.emptyList()
 * → **data=[]（空数组，仍成功 200）**。
 */
@Schema(
		name = "MemberCardDefaultGradeEmptyEnvelope",
		description = "无默认等级（data 为空数组 []，仍成功 200）")
public class MemberCardDefaultGradeEmptyEnvelopeDoc {

	@Schema(description = "业务码，固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "固定空数组 []", example = "[]")
	public List<Object> data;
}