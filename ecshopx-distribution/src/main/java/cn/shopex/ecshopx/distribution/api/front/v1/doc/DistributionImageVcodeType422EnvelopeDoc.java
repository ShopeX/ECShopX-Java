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
 * 仅 OpenAPI 文档；type 非法失败（**真实 HTTP 422 标准 ApiResult**，ResourceException(图片验证码类型错误) → 类级 resource=PLAIN）。type 白名单仅 bind（缺省 bind；非 ^[a-zA-Z0-9_-]{1,48}$ 归 __invalid__ 同样拒绝）。
 */
@Schema(name = "DistributionImageVcodeType422Envelope")
public class DistributionImageVcodeType422EnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(description = "固定文案", example = "图片验证码类型错误")
	public String msg;
}
