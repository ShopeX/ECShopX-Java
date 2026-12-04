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
 * 仅 OpenAPI 文档；adapay 支付信息未配置 data（**编辑端点抛 BadRequestException → DINGO_400 嵌入 400**；创建端点同文案为 ResourceException 422，形态不同）。
 */
@Schema(name = "AdapayPromoterAppIdMissing400Data")
public class AdapayPromoterAppIdMissing400DataDoc {

	@Schema(description = "错误文案，固定", example = "adapay 支付信息未配置")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200；DINGO_400）", example = "400")
	public Integer status_code;
}
