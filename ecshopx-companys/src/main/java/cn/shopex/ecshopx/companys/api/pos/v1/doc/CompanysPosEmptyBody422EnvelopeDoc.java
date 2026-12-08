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

package cn.shopex.ecshopx.companys.api.pos.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；POS **请求体缺失**信封（**HTTP 仍 200**）。
 *
 * <p>{@code @FlexibleBody} 默认 required=true：JSON body 为空、或非 JSON 时参数表为空 →
 * {@code BadRequestException("请求体不能为空")}；类级 {@code badRequest = DINGO_422} →
 * {@code dingoStyleError} → {@code {"data":{message,status_code:422}}}，HTTP 200。
 */
@Schema(
		name = "CompanysPosEmptyBody422Envelope",
		description = "POS 请求体缺失（HTTP 200，data.status_code=422）")
public class CompanysPosEmptyBody422EnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosEmptyBody422DataDoc data;

	@Schema(name = "CompanysPosEmptyBody422Data")
	public static class CompanysPosEmptyBody422DataDoc {

		@Schema(description = "固定文案", example = "请求体不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}