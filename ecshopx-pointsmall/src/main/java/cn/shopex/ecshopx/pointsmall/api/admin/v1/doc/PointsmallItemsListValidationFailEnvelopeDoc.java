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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；点商城商品列表分页校验失败信封（HTTP 仍 200）：
 * page/pageSize 缺失/非整数/page<1/超 int → BadRequestException「获取商品列表出错.」+ fieldErrors，
 * **控制器局部 @ExceptionHandler**（ItemsController:115-129）写出
 * {@code {"data":{message,status_code:422,errors:{page:[...],pageSize:[...]}}}}。
 * errors 值：validation.required（缺失/空白）/ validation.integer（非整数或超 int）/ validation.min.numeric（page<1）。
 */
@Schema(
		name = "PointsmallItemsListValidationFailEnvelope",
		description = "分页校验失败（HTTP 200，data.status_code=422 + errors 字段错误）")
public class PointsmallItemsListValidationFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsListValidationFailDataDoc data;

	@Schema(name = "PointsmallItemsListValidationFailData")
	public static class PointsmallItemsListValidationFailDataDoc {

		@Schema(description = "错误文案，固定「获取商品列表出错.」", example = "获取商品列表出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;

		@Schema(description = "字段错误（键 page/pageSize；值 validation.required / validation.integer / validation.min.numeric）",
				example = "{\"page\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}