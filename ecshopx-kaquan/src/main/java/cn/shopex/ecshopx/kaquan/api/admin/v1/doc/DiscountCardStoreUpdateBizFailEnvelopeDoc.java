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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改卡券库存业务失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code DiscountCardStoreUpdateService.updateStore} 调整后库存 >2147483647 →
 * ResourceException("库存字段超出最大值")；不在专属 Advice 范围（仅 BadRequest），经 {@code GlobalExceptionHandler}
 * 类级 @DingoResponse(resource=DINGO) 分支 → {"data":{message,status_code:422}}（无嵌入码缺省 422，无 errors 键）。
 */
@Schema(
		name = "DiscountCardStoreUpdateBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class DiscountCardStoreUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public DiscountCardStoreUpdateBizFailDataDoc data;

	@Schema(name = "DiscountCardStoreUpdateBizFailData")
	public static class DiscountCardStoreUpdateBizFailDataDoc {

		@Schema(description = "错误文案，固定：库存字段超出最大值", example = "库存字段超出最大值")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}