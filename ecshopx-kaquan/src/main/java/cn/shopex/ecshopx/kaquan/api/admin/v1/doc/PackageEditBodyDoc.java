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
 * 仅 OpenAPI 文档；编辑卡券包请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code PackageController.editPackage} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * {@code CardPackageEditService.editPackage}：仅读取 package_id/title/package_describe 三键。
 * package_id null/＜1/非 Long → BadRequest「卡券包ID必填」；title 非 String/trim 空/＞10 字 →「券包标题必填且最多10字」；
 * package_describe 键存在且非 null 时非 String/＞20 字 →「券包描述最多20字」（null → 空串）。
 * 查无 row_status=1 行或更新 0 行 → Resource「未找到该卡券包信息」。company_id 取 JWT。
 */
@Schema(
		name = "PackageEditBody",
		description = "编辑卡券包入参（仅 package_id/title/package_describe 被读取；query/form 与 JSON body 合并，body 覆盖）")
public class PackageEditBodyDoc {

	@Schema(
			description = "卡券包 ID（必填；数值或正整数串（≥1）；null/＜1/非 Long → 包装 422「卡券包ID必填」；查无 row_status=1 行 → 包装 422「未找到该卡券包信息」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object package_id;

	@Schema(
			description = "券包标题（必填；须字符串，trim 后非空且 ≤10 字；否则包装 422「券包标题必填且最多10字」；同步多语言切片）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "新人券包")
	public String title;

	@Schema(
			description = "券包描述（可选；键存在且非 null 时须字符串且 ≤20 字，否则包装 422「券包描述最多20字」；null → 空串；同步多语言切片）",
			example = "注册即送")
	public String package_describe;
}