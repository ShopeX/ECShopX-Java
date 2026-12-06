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
 * 仅 OpenAPI 文档；H5 心愿单添加参数失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO_400 路径：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一文案（MembersController.addArticleFav）：没有选择收藏的心愿单（path article_id trim 后空白或非 Long 数字串）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontArticleFavAddParam400Envelope",
		description = "心愿单添加参数失败信封（HTTP 200，data.status_code=400）")
public class MembersFrontArticleFavAddParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontArticleFavAddParam400DataDoc data;

	@Schema(name = "MembersFrontArticleFavAddParam400Data")
	public static class MembersFrontArticleFavAddParam400DataDoc {

		@Schema(description = "错误文案，固定 没有选择收藏的心愿单", example = "没有选择收藏的心愿单")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
