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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；address 缺失失败（**真实 HTTP 400 标准 ApiResult**，BadRequestException(详细地址必填) → 类级 badRequest=NONE）。触发：address null/空串/字面 0（在租户校验之前）。
 */
@Schema(name = "DistributionAreaByAddressFail400Envelope")
public class DistributionAreaByAddressFail400EnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "固定文案", example = "详细地址必填")
	public String msg;
}
