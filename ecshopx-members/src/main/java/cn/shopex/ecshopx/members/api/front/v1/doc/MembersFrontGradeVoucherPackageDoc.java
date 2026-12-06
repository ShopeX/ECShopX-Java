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
 * 仅 OpenAPI 文档；等级绑定券包摘要行（CardPackageBindListQueryService.getBindPackageList 5 键；
 * grade 触发且 row_status=1）。重建自同源 kaquan VoucherPackageDoc（members 无 kaquan 依赖）。
 */
@Schema(name = "MembersFrontGradeVoucherPackage", description = "券包摘要 5 键")
public class MembersFrontGradeVoucherPackageDoc {

	@Schema(description = "券包 ID", example = "5")
	public Long package_id;

	@Schema(description = "券包名", example = "新人券包", nullable = true)
	public String title;

	@Schema(description = "券包说明", nullable = true)
	public String package_describe;

	@Schema(description = "限领次数", example = "1", nullable = true)
	public Integer limit_count;

	@Schema(description = "已发放数", example = "10", nullable = true)
	public Integer get_num;
}
