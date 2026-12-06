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
 * 仅 OpenAPI 文档；H5 心愿单删除业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO_400 路径：
 * BadRequestException → {"data":{message,status_code}}，**fieldErrors 不展开、无 code/msg 键**）。
 * 固定文案与嵌入码（证据 MembersController.deleteArticleFav / parseArticleIdForDeleteArticleFav /
 * MemberArticleFavRemoveService.deleteArticleFav）：
 * 422 删除收藏心愿单出错.（article_id null/空白串/空数组，或解包后为空；构造虽携带
 * errors.article_id=[validation.required]，但全局 DINGO 路径不透出 errors）；
 * 400 参数有误（多元素数组/Map/布尔/非数字串/其他类型；服务层 companyId/userId ≤0 或 articleId==0）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontArticleFavDeleteBizFailEnvelope",
		description = "心愿单删除业务失败信封（HTTP 200，data.status_code=422/400）")
public class MembersFrontArticleFavDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontArticleFavDeleteBizFailDataDoc data;

	@Schema(name = "MembersFrontArticleFavDeleteBizFailData")
	public static class MembersFrontArticleFavDeleteBizFailDataDoc {

		@Schema(description = "错误文案：删除收藏心愿单出错.（422）/ 参数有误（400）", example = "删除收藏心愿单出错.")
		public String message;

		@Schema(description = "嵌入状态码（HTTP 仍为 200）：422 必填缺失 / 400 参数形态或取值非法", example = "422")
		public Integer status_code;
	}
}
