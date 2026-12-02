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
 * 仅 OpenAPI 文档；校验卡券包等级限制冲突行（PackageController.checkCardPackageGradeLimit）。
 * 证据：{@code CardPackageGradeLimitCheckService.buildRow} 4 固定键；grade_id 为字符串化的请求等级 ID；
 * grade_name 取 membercard_grade/vip_grade 名称（查无 → 空串）；按 包标题_cardId 去重。
 */
@Schema(name = "PackageCheckGradeLimitRow", description = "等级限制冲突行（4 固定键）")
public class PackageCheckGradeLimitRowDoc {

	@Schema(description = "券包标题", example = "新人券包")
	public String package_title;

	@Schema(description = "冲突券标题", example = "满减券")
	public String title;

	@Schema(description = "请求等级 ID（字符串化）", example = "1")
	public String grade_id;

	@Schema(description = "等级名称（查无 → 空串）", example = "普通会员")
	public String grade_name;
}