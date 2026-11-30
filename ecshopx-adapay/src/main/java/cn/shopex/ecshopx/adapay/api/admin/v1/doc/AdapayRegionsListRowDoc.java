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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；省市列表行（四位码），对应运行时 {@code AdapayRegionsListRowDto}
 * （SnakeCase；数据来源 adapay_regions）。
 */
@Schema(name = "AdapayRegionsListRow", description = "省市列表行（snake_case，4 键）")
public class AdapayRegionsListRowDoc {

	@Schema(description = "地区记录 id（adapay_regions.id）", example = "1")
	public Long id;

	@Schema(description = "地区名称", example = "北京市")
	public String area_name;

	@Schema(description = "父级记录 id（0 为顶级省）", example = "0")
	public Long pid;

	@Schema(description = "地区编码（四位码，如 0011/1100）", example = "0011")
	public String area_code;
}