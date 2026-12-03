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
 * 仅 OpenAPI 文档；删除商品 ID 校验失败信封（HTTP 仍 200）：
 * item_id 空白/非正整数/超 long → BadRequestException「删除商品出错.」+ fieldErrors，
 * **控制器局部 @ExceptionHandler**（ItemsController:115-129）写出
 * {@code {"data":{message,status_code:422,errors:{item_id:[...]}}}}。
 * errors 值：validation.required（空白）/ validation.integer（非 ^\d+$ 或超 long）/ validation.min.numeric（<1）。
 */
@Schema(
		name = "PointsmallItemsDeleteValidationFailEnvelope",
		description = "ID 校验失败（HTTP 200，data.status_code=422 + errors）")
public class PointsmallItemsDeleteValidationFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsDeleteValidationFailDataDoc data;

	@Schema(name = "PointsmallItemsDeleteValidationFailData")
	public static class PointsmallItemsDeleteValidationFailDataDoc {

		@Schema(description = "错误文案，固定「删除商品出错.」", example = "删除商品出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;

		@Schema(description = "字段错误（键 item_id；值 validation.required / validation.integer / validation.min.numeric）",
				example = "{\"item_id\":[\"validation.integer\"]}")
		public Map<String, List<String>> errors;
	}
}