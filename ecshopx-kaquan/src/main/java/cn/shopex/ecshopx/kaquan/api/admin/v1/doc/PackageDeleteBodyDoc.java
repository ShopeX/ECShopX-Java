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
 * 仅 OpenAPI 文档；删除卡券包请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code PackageController.deletePackage} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * package_id 字符串化后经 parsePackageIdForDetails：null/空白/非 Long/＜1 → BadRequest「卡券包ID必填」→
 * 全局 Dingo(DINGO_422) 包装 HTTP 200 {data:{message,status_code:422}}（无 errors 键）。
 * **仅读取 package_id**；company_id 取 JWT。软删除（row_status=0）按 package_id+company_id 更新，
 * 无存在性检查——行不存在亦成功（幂等）。
 */
@Schema(
		name = "PackageDeleteBody",
		description = "删除卡券包入参（仅 package_id 被读取；query/form 与 JSON body 合并，body 覆盖；软删除幂等）")
public class PackageDeleteBodyDoc {

	@Schema(
			description =
					"卡券包 ID（必填；数值或正整数串（≥1）；null/空白/非 Long/＜1 → 包装 422「卡券包ID必填」；"
							+ "行不存在亦成功（软删除 row_status=0，幂等））",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object package_id;
}