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
 * 仅 OpenAPI 文档；更新外部小程序配置请求体（{@code @FlexibleBody Map}，**仅 body 通道**）。
 * 证据：{@code WxExternalConfigUpdateService.updateWxExternalConfig}（:40-124）：
 * 仅读 app_name/app_id/app_desc 三键，其余键忽略。
 * app_name 必填（null/空白 → 422 请填写小程序名称），String.valueOf trim；
 * app_id 可选（containsKey 且非 null 且 trim 非空才更新；**全局唯一排除自身查重**，
 * 已存在 → 422 app_id已存在）；app_desc 可选（containsKey 且非 null 才更新，
 * 字符串原样/其他 String.valueOf）；缺失键保留原值。
 */
@Schema(
		name = "CompanysWxExternalConfigUpdateBody",
		description = "更新外部小程序配置请求体（仅 3 键生效；app_name 必填；缺失键保留原值；仅 body 通道）")
public class CompanysWxExternalConfigUpdateBodyDoc {

	@Schema(
			description = "小程序名称（**必填**；null/空白 → 422 请填写小程序名称；String.valueOf trim）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例小程序")
	public Object app_name;

	@Schema(
			description = "小程序 APPID（可选；携带且 trim 非空才更新；**全局唯一排除自身查重（跨公司）**，"
					+ "已存在 → 422 app_id已存在；缺失/空白保留原值）",
			example = "wx1234567890abcdef")
	public Object app_id;

	@Schema(description = "描述（可选；携带且非 null 才更新：字符串原样，其他 String.valueOf；缺失/null 保留原值）",
			example = "外部小程序描述")
	public Object app_desc;
}