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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑 Web 菜单请求体（@FlexibleBody 类型化 DTO UpdateWebMenuRequest，3 键全可选，未知键忽略）。
 * JSON 与表单/query 双通道；body 整体缺失 → resolver 422「请求体不能为空」；JSON body 非法 JSON/字段类型不匹配 → 真实 400「请求体格式错误」。
 * 非 null 才更新：name/key trim 后空 → 422「name 不能为空」/「key 不能为空」；key 同公司重复（排除自身）→ 422「同一店铺下 key 已存在」；status 无枚举校验原样存。
 */
@Schema(name = "ThemeWebMenuUpdateBody")
public class ThemeWebMenuUpdateBodyDoc {

	@Schema(description = "菜单名称（非 null 才更新；trim 空 → 422「name 不能为空」）", example = "主导航（改）")
	public String name;

	@Schema(description = "菜单标识符（非 null 才更新；trim 空 → 422「key 不能为空」；同公司重复排除自身 → 422「同一店铺下 key 已存在」）", example = "main")
	public String key;

	@Schema(description = "状态（1=启用 0=禁用；**无枚举校验**，非 null 原样存）", example = "1")
	public Integer status;
}
