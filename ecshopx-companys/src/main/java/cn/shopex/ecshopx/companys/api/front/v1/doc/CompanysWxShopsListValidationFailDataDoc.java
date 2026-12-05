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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；门店列表分页校验失败 data（BadRequest fieldErrors → **局部 ExceptionHandler 展开 errors**；HTTP 200 嵌入 422）。
 * message=获取微信门店列表出错.；errors 键 page/pageSize：validation.required（缺失/空白）/validation.integer（非整数）/validation.min.numeric（<1）/validation.max.numeric（pageSize>50）。
 */
@Schema(name = "CompanysWxShopsListValidationFailData")
public class CompanysWxShopsListValidationFailDataDoc {

	@Schema(description = "固定文案（半角句号原样）", example = "获取微信门店列表出错.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（fieldErrors 分支）", example = "422")
	public Integer status_code;

	@Schema(description = "字段错误（page/pageSize → 校验码数组）", example = "{\"pageSize\":[\"validation.max.numeric\"]}")
	public java.util.Map<String, java.util.List<String>> errors;
}
