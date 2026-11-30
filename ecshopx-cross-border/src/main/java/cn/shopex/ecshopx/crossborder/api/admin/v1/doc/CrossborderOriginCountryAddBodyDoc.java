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
 * 仅 OpenAPI 文档；产地国添加&修改请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code OriginCountryController.isAdd}（:258-313）+
 * {@code mergeInputLikeFlexibleResolver}（:388-399，**Content-Type 依赖**：application/json →
 * query 首个非空白值并入 + body 覆盖；其他 Content-Type → 仅 body）。
 * 仅读 origincountry_name/origincountry_img_url 两键，其余键忽略。
 * name 校验（validatedOriginCountryName:282-297）：须 String、trim 非空、码点数 ≤20，
 * 否则 422「国家名称不能为空,且长度不大于20个字。」；
 * img 校验（:299-311）：须 String、trim 非空，否则 422「国旗图片不能为空」。
 */
@Schema(
		name = "CrossborderOriginCountryAddBody",
		description = "产地国添加&修改请求体（仅 2 键生效，均必填 String；其余键忽略；"
				+ "application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class CrossborderOriginCountryAddBodyDoc {

	@Schema(
			description = "产地国名称（**必填 String**；trim 非空且码点数 ≤20；"
					+ "非 String/空白/超长 → 422 国家名称不能为空,且长度不大于20个字。；"
					+ "公司内 state=1 重名 → 422 该国家已经存在）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "日本")
	public String origincountry_name;

	@Schema(
			description = "产地国国旗图片 URL（**必填 String**；trim 非空，否则 422 国旗图片不能为空；无格式校验）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "https://example.com/flag-jp.png")
	public String origincountry_img_url;
}