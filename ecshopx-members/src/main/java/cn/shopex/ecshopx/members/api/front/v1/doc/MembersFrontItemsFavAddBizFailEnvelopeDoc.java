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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 收藏商品业务失败信封（**HTTP 仍 200**，双路径）：
 * BadRequestException（path item_id trim 后空白 → 没有选择收藏的商品）→ GlobalExceptionHandler DINGO_400 →
 * {"data":{message,status_code:400}}；
 * ResourceException → MembersFrontV1ExceptionAdvice → {"data":{message,status_code:422}}——
 * 商品不存在（path 非 Long 数字串，或 SKU 快照主键未命中：normal 查 items / pointsmall 查 pointsmall_items）/
 * 最多可以收藏100个商品（当前用户收藏数 ≥100，先于幂等判定）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontItemsFavAddBizFailEnvelope",
		description = "收藏商品业务失败信封（HTTP 200，data.status_code=400/422）")
public class MembersFrontItemsFavAddBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontItemsFavAddBizFailDataDoc data;

	@Schema(name = "MembersFrontItemsFavAddBizFailData")
	public static class MembersFrontItemsFavAddBizFailDataDoc {

		@Schema(description = "错误文案：没有选择收藏的商品（400）/ 商品不存在（422）/ 最多可以收藏100个商品（422）", example = "商品不存在")
		public String message;

		@Schema(description = "嵌入状态码（HTTP 仍为 200）：400 path 空白 / 422 非数字、商品未命中、上限", example = "422")
		public Integer status_code;
	}
}
