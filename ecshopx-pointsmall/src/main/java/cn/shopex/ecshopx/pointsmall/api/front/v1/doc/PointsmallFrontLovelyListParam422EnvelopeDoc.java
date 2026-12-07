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
 * 仅 OpenAPI 文档；猜你喜欢商品列表校验失败信封（**HTTP 仍 200**，控制器局部 @ExceptionHandler(ResourceException)：
 * ResourceException("获取商品列表出错.", fieldErrors) → {"data":{message,status_code:422,errors}}）。
 * errors 固定键 item_id → 校验码数组：validation.required（缺失/空白）、validation.integer（非正整数格式）、
 * validation.min.numeric（<1）。
 */
@Schema(
		name = "PointsmallFrontLovelyListParam422Envelope",
		description = "猜你喜欢校验失败信封（HTTP 200，data.status_code=422，errors 展开）")
public class PointsmallFrontLovelyListParam422EnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallFrontLovelyListParam422DataDoc data;

	@Schema(name = "PointsmallFrontLovelyListParam422Data")
	public static class PointsmallFrontLovelyListParam422DataDoc {

		@Schema(description = "错误文案，固定 获取商品列表出错.", example = "获取商品列表出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段校验错误（键 item_id → validation.required/integer/min.numeric）",
				example = "{\"item_id\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}