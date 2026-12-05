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
 * 仅 OpenAPI 文档；指定或默认门店信息成功信封（标准 ApiResult）。data 二态：79 键格式化行 + 条件 *_lang 8 种（DistributionDefaultDetailRow 同构，复用）/ 无店铺 → []。
 * 解析：distributor_id>0 且行存在（**显式路径不校验 is_valid**）→ 该行；否则 resolveForCompanyShop（有效行 → 默认店 → 总店，总店 distributor_id 覆写 0）。
 */
@Schema(name = "DistributionDistributorInfoSuccessEnvelope")
public class DistributionDistributorInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "店铺行（79 键 + 条件 *_lang）/ 无店铺 []", oneOf = {DistributionDefaultDetailRowDoc.class, java.util.List.class})
	public Object data;
}
