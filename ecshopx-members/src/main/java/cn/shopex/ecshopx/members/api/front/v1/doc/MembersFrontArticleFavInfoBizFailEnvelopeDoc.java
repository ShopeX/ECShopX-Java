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
 * 仅 OpenAPI 文档；H5 心愿单查询鉴权合并失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一文案（MembersController.getArticleFavInfo / parseMergedAuthBusinessIdForArticleFav）：获取用户信息失败——
 * 合并 map（query 铺底 → 拦截器 company_id 属性覆写 → claims putAll 覆写）缺 user_id/company_id 键，
 * 或值空白/非 Long/≤0。**query article_id 参数缺失时先返回 data=[]，不走本分支**。
 * 拦截器 JWT 失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontArticleFavInfoBizFailEnvelope",
		description = "心愿单查询鉴权合并失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontArticleFavInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontArticleFavInfoBizFailDataDoc data;

	@Schema(name = "MembersFrontArticleFavInfoBizFailData")
	public static class MembersFrontArticleFavInfoBizFailDataDoc {

		@Schema(description = "错误文案，固定 获取用户信息失败", example = "获取用户信息失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
