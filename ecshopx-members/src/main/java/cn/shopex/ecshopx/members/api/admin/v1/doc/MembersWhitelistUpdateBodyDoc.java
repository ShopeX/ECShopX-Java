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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新白名单请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersWhitelistController.updateData}（:331-367）merged=query+body（body 覆盖）+
 * resolveMergedScalarString（:191-203 原行号）——name：String 原样 / Number → BigDecimal stripTrailingZeros plain string /
 * 其它类型 → 422「参数格式错误」；{@code MembersWhitelistUpdateDataService.updateData}（:40-72）name trim 空白 → 422「缺少姓名」。
 * 仅读取 1 键 name。双通道：query 与 body 等价，body 覆盖。
 */
@Schema(name = "MembersWhitelistUpdateBody", description = "更新白名单请求体（仅 name 键，必填）")
public class MembersWhitelistUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "姓名（必填；trim 非空否则 422「缺少姓名」；接受字符串或数字〔数字转 plain string〕；其它类型 → 422「参数格式错误」）",
			example = "张三")
	public String name;
}