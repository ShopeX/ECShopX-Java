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
 * 仅 OpenAPI 文档；地区权限添加请求体（{@code @FlexibleBody Map}，缺省 required=true）。
 * 证据：{@code RegionauthController.add} → {@code RegionauthCreateService.create}
 * （仅读 regionauth_name 一键：stringValue 后 trim，空「地区名称不能为空」，>50「地区名称长度不能超过50」；
 * 其余键忽略；不合并 query）。
 */
@Schema(
		name = "CompanysRegionauthAddBody",
		description = "地区权限添加请求体（仅 regionauth_name 一键生效，其余键忽略；空体报「请求体不能为空」）")
public class CompanysRegionauthAddBodyDoc {

	@Schema(
			description = "地区名称（必填；null/非字符串经 String.valueOf 归一后 trim；空「地区名称不能为空」422；"
					+ "长度 >50「地区名称长度不能超过50」422）",
			example = "华东区", requiredMode = Schema.RequiredMode.REQUIRED)
	public String regionauth_name;
}