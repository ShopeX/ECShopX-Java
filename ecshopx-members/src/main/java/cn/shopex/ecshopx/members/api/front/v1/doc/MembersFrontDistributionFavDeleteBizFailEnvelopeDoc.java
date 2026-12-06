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
 * 仅 OpenAPI 文档；H5 取消收藏店铺业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO_400 路径：
 * BadRequestException（embedded 422）→ {"data":{message,status_code:422}}，**fieldErrors 不展开、无 code/msg 键**）。
 * 固定文案（证据 MembersController.deleteDistributionFav / resolveDistributorIdForDeleteDistributionFav /
 * MemberDistributionFavRemoveService.deleteDistributionFav）：
 * 删除收藏店铺出错.（distributor_id null/空白串/空数组，或解包后为空；构造虽携带
 * errors.distributor_id=[validation.required]，但全局 DINGO 路径不透出 errors）；
 * 参数有误（多元素数组/Map/布尔/0 值；服务层 companyId/userId ≤0 或 distributor_id null/0）。
 * **本端点失败全部嵌入 422，无嵌入 400 分支**（区别于心愿单删除）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontDistributionFavDeleteBizFailEnvelope",
		description = "取消收藏店铺业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontDistributionFavDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontDistributionFavDeleteBizFailDataDoc data;

	@Schema(name = "MembersFrontDistributionFavDeleteBizFailData")
	public static class MembersFrontDistributionFavDeleteBizFailDataDoc {

		@Schema(description = "错误文案：删除收藏店铺出错.（必填缺失）/ 参数有误（形态或 0 值非法）", example = "删除收藏店铺出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
