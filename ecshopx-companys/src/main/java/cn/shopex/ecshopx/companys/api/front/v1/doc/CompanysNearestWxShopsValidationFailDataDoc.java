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
 * 仅 OpenAPI 文档；经纬度校验失败 data（**控制器局部 @ExceptionHandler 展开 errors**；HTTP 200）：message=经纬度范围错误. + errors={lng|lat:[validation.required|validation.numeric]} + status_code=422。
 */
@Schema(name = "CompanysNearestWxShopsValidationFailData")
public class CompanysNearestWxShopsValidationFailDataDoc {

	@Schema(description = "固定文案（半角句号原样）", example = "经纬度范围错误.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;

	@Schema(description = "字段错误（键 lng/lat；值 validation.required〔键存在但空白〕/validation.numeric〔非数字/非有限〕）", example = "{\"lat\":[\"validation.numeric\"]}")
	public java.util.Map<String, java.util.List<String>> errors;
}
