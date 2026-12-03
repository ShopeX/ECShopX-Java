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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；请求体格式错误信封（**真实 HTTP 400 标准 ApiResult**）：
 * {@code GlobalExceptionHandler.handleNotReadable}（HttpMessageNotReadableException）→
 * {@code ApiResult.fail(400, "请求体格式错误")}（NON_NULL，data 省略）。
 * 保存基础设置 collectSaveBaseParams 的 readValue 无包装——非对象/非法 JSON 直达此形态。
 */
@Schema(name = "MerchantBodyNotReadablePlainEnvelope")
public class MerchantBodyNotReadablePlainEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "固定文案", example = "请求体格式错误")
	public String msg;
}