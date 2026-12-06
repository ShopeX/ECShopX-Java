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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 方案点赞业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code KuController.updateDesignLikeCount}——body 缺失/design_id/plan_id/is_like 空白 → 「参数错误」；
 * {@code KujialeDesignerWorksLikeSaveService.saveLike}——**任何内部异常（含重复点赞「已经点赞过」）统一转「点赞异常」**。
 * 会话缺陷走专属过滤器/控制器 UnauthorizedException → 真实 401 Dingo 401001（见 401 响应）。
 */
@Schema(
		name = "KujialeFrontLikeBizFailEnvelope",
		description = "方案点赞失败包装信封（HTTP 200，data.status_code=422）")
public class KujialeFrontLikeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KujialeFrontLikeBizFailDataDoc data;

	@Schema(name = "KujialeFrontLikeBizFailData")
	public static class KujialeFrontLikeBizFailDataDoc {

		@Schema(description = "错误文案（参数错误 / 点赞异常）", example = "点赞异常")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}