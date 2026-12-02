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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取用户可用优惠券参数类型错误（**真实 HTTP 400**）。
 * 证据：user_id/distributor_id（long）、page_no/page_size（int）为非数值时 Spring 抛 MethodArgumentTypeMismatchException，
 * {@code GlobalExceptionHandler.handleTypeMismatch} → HTTP 400 ApiResult.fail(400,"参数类型错误: "+name)（无 data 键）。
 */
@Schema(
		name = "UserDiscountUserCardListParamTypeError",
		description = "参数类型错误（真实 HTTP 400，{code:400,msg:\"参数类型错误: <name>\"}，无 data）")
public class UserDiscountUserCardListParamTypeErrorDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案：参数类型错误: user_id / distributor_id / page_no / page_size", example = "参数类型错误: user_id")
	public String msg;
}