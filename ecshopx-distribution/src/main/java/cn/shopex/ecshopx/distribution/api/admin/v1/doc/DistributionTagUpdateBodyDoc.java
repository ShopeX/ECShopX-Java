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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新店铺标签请求体（{@code @FlexibleBody Map}，DistributorTagsController:538-566 →
 * {@code DistributorTagsCreateParamValidator.firstValidationErrorOrNullForUpdate}）。
 * tag_name/tag_color/font_color 必填 trim 非空（缺失/空白 → 「标签名称不能为空」/「标签颜色」/「标签字体颜色」）；
 * front_show **仅在存在时**校验 0/1（无效 → 「前台显示类型错误」）；description 可选。
 * 上述校验消息经控制器 dingoValidation422 → HTTP 200 {data:{message,status_code:422}}。路径 tagId 无效/标签不存在 → 「未查询到更新数据」422。
 */
@Schema(name = "DistributionTagUpdateBody")
public class DistributionTagUpdateBodyDoc {

	@Schema(
			description = "标签名称（必填，trim 非空；空白 → 422「标签名称不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "优质")
	public String tag_name;

	@Schema(
			description = "标签颜色（必填，trim 非空；空白 → 422「标签颜色」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "#ff1939")
	public String tag_color;

	@Schema(
			description = "字体颜色（必填，trim 非空；空白 → 422「标签字体颜色」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "#ffffff")
	public String font_color;

	@Schema(
			description = "前台是否显示（可选；存在时须 0 否/1 是，无效 → 422「前台显示类型错误」）",
			allowableValues = {"0", "1"},
			example = "0")
	public Integer front_show;

	@Schema(description = "标签描述（可选）", nullable = true)
	public String description;
}