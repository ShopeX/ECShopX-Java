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
 * 仅 OpenAPI 文档；地区权限状态操作请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code RegionauthController.enable}（FlexibleHttpServletParameterMap.toObjectMap query 并入，body 覆盖）→
 * {@code RegionauthEnableService.enable}（仅读 enable 一键：null→false；Boolean 原样；Number 仅 1→true；
 * String trim 后空/"0"→false，Double.parseDouble==1→true，其余→false；缺失即禁用）。
 */
@Schema(
		name = "CompanysRegionauthEnableBody",
		description = "地区权限状态操作请求体（仅 enable 一键生效，其余键忽略；"
				+ "query 与 body 同名键 body 优先；缺失/null 一律置禁用 state=0）")
public class CompanysRegionauthEnableBodyDoc {

	@Schema(
			description = "启用开关（可选；归一：Boolean true / 数值 1 / 字符串 trim 后解析为 1（\"1\"/\"1.0\"）→ state=1 启用；"
					+ "其余（含缺失/null/false/0/\"0\"/空串/非数字串/其他数值）→ state=0 禁用）",
			example = "1")
	public Object enable;
}