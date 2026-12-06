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
 * 仅 OpenAPI 文档；H5 删除收藏商品成功信封（标准 ApiResult，front MembersController.deleteItemsFav）。
 * 证据：{@code MemberItemsFavRemoveService.removeItemsFav}——is_empty=true 删除当前用户全部收藏；
 * false 按 item_id 等值（1 个）或 IN（多个）删除。**data.status 为 Integer 删除行数**（非 Boolean；0 行命中也成功）。
 * 失败均为嵌入 422 信封（MembersFrontItemsFavDeleteBizFailEnvelope）或真实 401/403。
 */
@Schema(name = "MembersFrontItemsFavDeleteSuccessEnvelope")
public class MembersFrontItemsFavDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MembersFrontItemsFavDeleteDataDoc data;

	@Schema(name = "MembersFrontItemsFavDeleteData")
	public static class MembersFrontItemsFavDeleteDataDoc {

		@Schema(description = "**删除行数（Integer，非 Boolean）**；0 行命中也返回 0 成功", example = "2")
		public Integer status;
	}
}
