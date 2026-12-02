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
 * 仅 OpenAPI 文档；校验卡券包等级限制请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code PackageController.checkCardPackageGradeLimit} **直接读取 body**（不经 merge，query/form 不读取）：
 * package_id_list 必填非空数组（元素数值/整数串，否则 BadRequest「卡券包ID列表必填」）；
 * set_type 必填字符串 grade/vip_grade（否则「卡券包ID必填」）；grade_id 必填 ≥1 Long（否则「等级ID必填」）。
 * 服务层逐包校验：包查无（row_status=1）→ Resource「未找到该卡券包信息」；包内券的 grade_ids/vip_grade_ids CSV
 * （null/空串/"0" 视为不限）含 ≠grade_id 的值 → 冲突行（按 包标题_cardId 去重）。
 */
@Schema(
		name = "PackageCheckGradeLimitBody",
		description = "校验卡券包等级限制入参（仅 JSON body 被读取；query/form 不读取）")
public class PackageCheckGradeLimitBodyDoc {

	@Schema(
			description = "卡券包 ID 列表（必填非空数组；元素数值或整数串；非数组/空/元素非法 → 包装 422「卡券包ID列表必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1]")
	public List<Object> package_id_list;

	@Schema(
			description = "设置类型（必填字符串；grade 会员等级 / vip_grade 付费会员等级；其他值 → 包装 422「卡券包ID必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "grade")
	public String set_type;

	@Schema(
			description = "等级 ID（必填；数值或整数串且 ≥1；缺失/非法/＜1 → 包装 422「等级ID必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object grade_id;
}