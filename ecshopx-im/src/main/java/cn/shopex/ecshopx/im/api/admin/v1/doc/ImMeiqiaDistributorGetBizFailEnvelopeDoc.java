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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取店铺美洽客服配置业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-im 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO_FIXED/badRequest=DINGO_FIXED）分支：BadRequest/Resource 均写出 {"data":{message,status_code:422}}（固定 422，无真实 400/422）。
 * 文案：店铺id必填（path distributor_id null/空串/\"0\"，BadRequest）；未开启店铺独立客服（公司 is_distributor_open 归一非 true，Resource）。
 * 公司未激活走 Forbidden 包装 403（见 ImMeiqiaGetForbiddenEnvelope）。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "ImMeiqiaDistributorGetBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 DINGO_FIXED）")
public class ImMeiqiaDistributorGetBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ImMeiqiaDistributorGetBizFailDataDoc data;

	@Schema(name = "ImMeiqiaDistributorGetBizFailData")
	public static class ImMeiqiaDistributorGetBizFailDataDoc {

		@Schema(description = "错误文案：店铺id必填 / 未开启店铺独立客服", example = "未开启店铺独立客服")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}