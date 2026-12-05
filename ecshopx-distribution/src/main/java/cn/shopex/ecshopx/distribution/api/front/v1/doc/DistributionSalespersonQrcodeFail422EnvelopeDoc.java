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
 * 仅 OpenAPI 文档；参数缺失失败（**真实 HTTP 422 标准 ApiResult**，ResourceException → 类级 resource=PLAIN）。文案：公司ID不能为空（company_id 解析 ≤0）/ 店铺ID不能为空（distributor_id 宽松解析 ≤0）。
 */
@Schema(name = "DistributionSalespersonQrcodeFail422Envelope")
public class DistributionSalespersonQrcodeFail422EnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(description = "错误文案（二种）", example = "店铺ID不能为空")
	public String msg;
}
