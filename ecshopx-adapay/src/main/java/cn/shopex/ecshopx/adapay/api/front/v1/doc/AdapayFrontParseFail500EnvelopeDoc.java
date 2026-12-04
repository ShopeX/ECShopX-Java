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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；真实 HTTP 500（**@FlexibleBody required=true + JSON CT 非法 JSON**：resolver 抛 JsonProcessingException，无专属 handler → GlobalExceptionHandler.handleException 兜底）：{code:500,msg:服务器内部错误}。
 * 注意：**不是 400**——handleNotReadable 仅覆盖 HttpMessageNotReadableException（标准 @RequestBody 管线），resolver 直接抛出的 JsonProcessingException 不走该分支。
 */
@Schema(name = "AdapayFrontParseFail500Envelope")
public class AdapayFrontParseFail500EnvelopeDoc {

	@Schema(description = "业务码，固定 500", example = "500")
	public Integer code;

	@Schema(description = "固定文案", example = "服务器内部错误")
	public String msg;
}
