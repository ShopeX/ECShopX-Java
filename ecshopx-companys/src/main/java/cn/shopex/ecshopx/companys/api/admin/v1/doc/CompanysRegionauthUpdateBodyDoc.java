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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；地区权限修改请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code RegionauthController.update}（FlexibleHttpServletParameterMap.toObjectMap query 并入，body 覆盖）→
 * {@code RegionauthUpdateService.update}（仅读 regionauth_name 一键：stringValue 后 trim，
 * 空「地区名称不能为空」，>50「地区名称长度不能超过50」；其余键忽略）。
 * 双通道：query regionauth_name 等价（body 优先）；键整体必填（可经 query 提供，故 body 本身可选）。
 */
@Schema(
		name = "CompanysRegionauthUpdateBody",
		description = "地区权限修改请求体（仅 regionauth_name 一键生效，其余键忽略；"
				+ "query 与 body 同名键 body 优先；键整体必填，可经等价 query 提供）")
public class CompanysRegionauthUpdateBodyDoc {

	@Schema(
			description = "地区名称（整体必填，可经等价 query 提供；null/非字符串经 String.valueOf 归一后 trim；"
					+ "空「地区名称不能为空」422；长度 >50「地区名称长度不能超过50」422）",
			example = "华东区")
	public String regionauth_name;
}