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
 * 仅 OpenAPI 文档；卡券包列表 list 行（PackageController.getList）。
 * 证据：{@code CardPackageListQueryService.getList}——select 仅 package_id/title/package_describe/limit_count/get_num，
 * 固定 5 键；package_id/limit_count/get_num null → 0（int），title/package_describe null → 空串；
 * {@code CardPackageMultiLangReadService.overlay} 按 country_code 语言分表覆盖 title/package_describe（仅非空值）。
 */
@Schema(name = "PackageListRow", description = "卡券包列表行（固定 5 键）")
public class PackageListRowDoc {

	@Schema(description = "券包 ID（整型；null → 0）", example = "1")
	public Integer package_id;

	@Schema(description = "券包标题（null → 空串）；country_code 语言分表非空值覆盖", example = "新人券包")
	public String title;

	@Schema(description = "券包描述（null → 空串）；country_code 语言分表非空值覆盖", example = "注册即送")
	public String package_describe;

	@Schema(description = "限领次数（null → 0）", example = "1")
	public Integer limit_count;

	@Schema(description = "已领取数量（null → 0）", example = "0")
	public Integer get_num;
}