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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺配送方式成功信封（标准 ApiResult；data 直接为数组）。店铺路径：is_ziti → ziti 行在前，is_delivery → delivery 行在后；均否/无店铺 → []。
 */
@Schema(name = "DistributionDeliveryTypeSuccessEnvelope")
public class DistributionDeliveryTypeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配送方式数组（0~2 行）")
	@ArraySchema(schema = @Schema(implementation = DistributionDeliveryTypeRowDoc.class))
	public List<Object> data;
}
