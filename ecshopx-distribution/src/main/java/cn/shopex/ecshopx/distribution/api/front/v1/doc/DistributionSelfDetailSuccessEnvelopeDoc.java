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
 * 仅 OpenAPI 文档；总部自提点店铺详情成功信封（标准 ApiResult）。data 二态：总店行（79 键 + 条件 *_lang，DistributionDefaultDetailRow 同构复用；**distributor_id 保留真实 id 不覆写 0**）/ company_id≤0 或无总店 → []。
 * 总店 SQL：distributor_self=1 LIMIT 1（不校验 is_valid）。
 */
@Schema(name = "DistributionSelfDetailSuccessEnvelope")
public class DistributionSelfDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "总店行（79 键 + 条件 *_lang）/ 空数组", oneOf = {DistributionDefaultDetailRowDoc.class, java.util.List.class})
	public Object data;
}
