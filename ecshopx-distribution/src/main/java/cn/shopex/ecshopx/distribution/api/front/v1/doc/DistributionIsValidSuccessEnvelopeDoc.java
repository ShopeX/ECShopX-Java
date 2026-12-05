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
 * 仅 OpenAPI 文档；is_valid 成功信封（标准 ApiResult）。data 以 allOf 合并原始 72 列与分支附加键；最小兜底仅 3 键；whitelist 无命中 {}。
 */
@Schema(name = "DistributionIsValidSuccessEnvelope")
public class DistributionIsValidSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "店铺行（72 列 + 分支附加键；见各类注释）", allOf = {DistributionIsValidRawRowDoc.class, DistributionIsValidDataDoc.class})
	public Object data;
}
