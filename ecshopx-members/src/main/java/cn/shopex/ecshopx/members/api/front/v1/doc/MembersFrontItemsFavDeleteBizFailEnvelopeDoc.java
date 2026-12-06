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
 * 仅 OpenAPI 文档；H5 删除收藏商品业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO_400 路径：
 * BadRequestException（embedded 422）→ {"data":{message,status_code:422}}，**fieldErrors 不展开、无 code/msg 键**）。
 * 唯一文案 删除收藏商品出错.（证据 MembersController.deleteItemsFav / MemberItemsFavRemoveService.removeItemsFav）；
 * 构造携带的 fieldErrors（不透出，仅代码语义）：is_empty → [validation.required]（双缺/null）/
 * [validation.in]（Boolean 或非 true/false 字符串）；item_ids → [validation.required_if]（is_empty=false 且缺失/全空）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontItemsFavDeleteBizFailEnvelope",
		description = "删除收藏商品业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontItemsFavDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontItemsFavDeleteBizFailDataDoc data;

	@Schema(name = "MembersFrontItemsFavDeleteBizFailData")
	public static class MembersFrontItemsFavDeleteBizFailDataDoc {

		@Schema(description = "错误文案，固定 删除收藏商品出错.", example = "删除收藏商品出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
