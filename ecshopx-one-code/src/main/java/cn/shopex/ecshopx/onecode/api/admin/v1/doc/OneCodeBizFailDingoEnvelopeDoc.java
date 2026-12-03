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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；一物一码 admin BadRequestException Dingo 失败信封（**HTTP 仍 200**）：
 * badRequest=DINGO_422 → {@code GlobalExceptionHandler.handleBadRequestByAnnotation} 写出
 * {@code {"data":{message,status_code}}}（缺省嵌入 422，嵌入码可覆盖；无 code 键）。
 * 批次列表来源：gate operator_type 空白 →「operator_type 不能为空」（嵌入 422）。
 */
@Schema(name = "OneCodeBizFailDingoEnvelope")
public class OneCodeBizFailDingoEnvelopeDoc {

	@Schema(description = "错误详情")
	public OneCodeBizFailDingoDataDoc data;

	@Schema(name = "OneCodeBizFailDingoData")
	public static class OneCodeBizFailDingoDataDoc {

		@Schema(description = "错误文案（如「operator_type 不能为空」）", example = "operator_type 不能为空")
		public String message;

		@Schema(description = "业务状态码（HTTP 仍为 200）：422 参数校验（嵌入码可覆盖）", example = "422")
		public Integer status_code;
	}
}