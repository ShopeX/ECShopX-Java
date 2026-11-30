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

package cn.shopex.ecshopx.crossborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存设置信息请求体（{@code @FlexibleBody(required=false) Map}，
 * **Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 → 仅 body）。
 * 证据：{@code CrossBorderSetSaveService.save}（:37-131）：仅读 tax_rate/quota_tip/crossborder_show/logistics
 * 四键，其余键忽略。tax_rate **必填**（null/trim 空白 → 422 税率不能为空；String trim / 其他 String.valueOf trim，
 * **无数值格式校验**，原样存字符串）；quota_tip/logistics 可选（null → null；String 原样不 trim；其他 String.valueOf）；
 * crossborder_show 可选（Boolean → 1/0；Number → intValue；String trim 空/非整数 → null；其他 → null）。
 * **更新分支四键全量覆盖（null 也写入）**；新建分支 show/logistics 仅非 null 时 set（其余走库默认）。
 */
@Schema(
		name = "CrossborderSetSaveBody",
		description = "保存设置信息请求体（仅 4 键生效；tax_rate 必填；更新时四键全量覆盖含 null；"
				+ "application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class CrossborderSetSaveBodyDoc {

	@Schema(
			description = "税率（**必填**；null/trim 空白 → 422 税率不能为空；String trim，其他 String.valueOf trim；"
					+ "无数值格式校验，原样存字符串）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0.1")
	public Object tax_rate;

	@Schema(description = "额度提示文案（可选；null → null；String 原样不 trim，其他 String.valueOf；更新时覆盖含 null）",
			example = "跨境电商年度额度提示")
	public Object quota_tip;

	@Schema(
			description = "跨境展示开关（可选；Boolean → 1/0；Number → intValue；String trim 空/非整数 → null；"
					+ "其他类型 → null；新建 null 走库默认 0，更新 null 覆盖为 null）",
			example = "1")
	public Object crossborder_show;

	@Schema(description = "物流说明（可选；null → null；String 原样不 trim，其他 String.valueOf；更新时覆盖含 null）",
			example = "跨境物流说明")
	public Object logistics;
}