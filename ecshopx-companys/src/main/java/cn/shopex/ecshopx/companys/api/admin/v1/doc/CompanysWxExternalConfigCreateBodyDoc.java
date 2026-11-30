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
 * 仅 OpenAPI 文档；创建外部小程序配置请求体（{@code @FlexibleBody Map}，**仅 body 通道**，
 * 控制器未合并 query）。证据：{@code WxExternalConfigCreateService.create}（:39-90）：
 * 仅读 app_id/app_name/app_desc 三键，其余键忽略。
 * app_id/app_name 必填（null/空白 → 422 请填写app_id / 请填小程序名称），String.valueOf trim；
 * app_desc 缺失/null 归 ""，否则字符串原样/其他 String.valueOf。
 * app_id **全局唯一**（跨公司查重）→ 已存在 422「app_id已存在」。
 */
@Schema(
		name = "CompanysWxExternalConfigCreateBody",
		description = "创建外部小程序配置请求体（仅 3 键生效；app_id/app_name 必填；其余键忽略；仅 body 通道）")
public class CompanysWxExternalConfigCreateBodyDoc {

	@Schema(
			description = "小程序 APPID（**必填**；null/空白 → 422 请填写app_id；String.valueOf trim；"
					+ "**全局唯一（跨公司查重）**，已存在 → 422 app_id已存在）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "wx1234567890abcdef")
	public Object app_id;

	@Schema(
			description = "小程序名称（**必填**；null/空白 → 422 请填小程序名称；String.valueOf trim）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例小程序")
	public Object app_name;

	@Schema(description = "描述（可选；缺失/null 归空串；字符串原样，其他类型 String.valueOf）", example = "外部小程序描述")
	public Object app_desc;
}