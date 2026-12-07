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

package cn.shopex.ecshopx.pointsmall.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；点商城商品列表校验失败信封（**HTTP 仍 200**，控制器局部 @ExceptionHandler：
 * BadRequestException("获取商品列表出错.", fieldErrors) → {"data":{message,status_code:422,errors}}——
 * **本控制器 BadRequest 默认嵌入 422**（类级 DINGO_422 + 局部 handler），且 **errors 字段展开**（区别于全局 DINGO 不展开）。
 * errors 固定键 page/pageSize → 校验码数组：validation.required（缺失/空白）、validation.integer（非整数/超 int）、
 * validation.min.numeric（<1）、validation.max.numeric（pageSize>50）。
 */
@Schema(
		name = "PointsmallFrontItemsListParam422Envelope",
		description = "商品列表校验失败信封（HTTP 200，data.status_code=422，errors 展开）")
public class PointsmallFrontItemsListParam422EnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallFrontItemsListParam422DataDoc data;

	@Schema(name = "PointsmallFrontItemsListParam422Data")
	public static class PointsmallFrontItemsListParam422DataDoc {

		@Schema(description = "错误文案，固定 获取商品列表出错.", example = "获取商品列表出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段校验错误（键 page/pageSize → 校验码数组 validation.required/integer/min.numeric/max.numeric）",
				example = "{\"page\":[\"validation.required\"],\"pageSize\":[\"validation.max.numeric\"]}")
		public Map<String, List<String>> errors;
	}
}