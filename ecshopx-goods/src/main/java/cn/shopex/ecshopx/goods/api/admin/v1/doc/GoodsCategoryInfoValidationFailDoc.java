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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分类详情查询参数校验失败体（**HTTP 200，直接 {data:{message,errors,status_code}}，无 code/msg 外层**）。
 * 证据：{@code ItemsCategoryController.parseCategoryInfoQueryParams} → CategoryInfoQueryParsed.validationError：
 * item_id 非整数 → errors={item_id:["validation.integer"]}；item_id<1 → ["validation.min.numeric"]；
 * is_point 非 0/1 → errors={is_point:["validation.in"]}；message 固定「参数错误.」，status_code 固定 422。
 */
@Schema(
		name = "GoodsCategoryInfoValidationFail",
		description = "查询参数校验失败（HTTP 200，{data:{message,errors,status_code:422}}，无 code/msg）")
public class GoodsCategoryInfoValidationFailDoc {

	@Schema(description = "校验错误详情")
	public GoodsCategoryInfoValidationFailDataDoc data;

	@Schema(name = "GoodsCategoryInfoValidationFailData")
	public static class GoodsCategoryInfoValidationFailDataDoc {

		@Schema(description = "固定文案「参数错误.」", example = "参数错误.")
		public String message;

		@Schema(
				type = "object",
				description = "字段错误映射（键为出错字段 item_id/is_point，值为错误码数组："
						+ "validation.integer 非整数 / validation.min.numeric 小于 1 / validation.in 非 0/1）",
				example = "{\"item_id\":[\"validation.integer\"]}")
		public Object errors;

		@Schema(description = "固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}