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
 * 仅 OpenAPI 文档；店铺售后地址成功信封（标准 ApiResult）。**data 三态**：正常 {address,distributor_info} / distributor_id 缺失、空白或 0 → [] / 非 Long → {address:{total_count:0,list:[]},distributor_info:[]}。
 */
@Schema(name = "DistributionAftersaleAddressSuccessEnvelope")
public class DistributionAftersaleAddressSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "正常对象 / 空数组（三态见类注释）", oneOf = {DistributionAftersaleAddressDataDoc.class, java.util.List.class})
	public Object data;
}
