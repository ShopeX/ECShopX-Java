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
 * 仅 OpenAPI 文档；H5 心愿单总数成功信封（标准 ApiResult，front MembersController.getArticleFavNum）。
 * 证据：{@code MemberArticleFavGetNumService.getArticleFavNum}——member_article_fav 按
 * company_id+user_id 计数（null → 0）。data 恒 1 键 total_count（Long）。
 * 只读，无副作用；无业务失败分支（鉴权失败 → 真实 401/403）。
 */
@Schema(name = "MembersFrontArticleFavNumSuccessEnvelope")
public class MembersFrontArticleFavNumSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "计数结果（恒 1 键）")
	public MembersFrontArticleFavNumDataDoc data;

	@Schema(name = "MembersFrontArticleFavNumData")
	public static class MembersFrontArticleFavNumDataDoc {

		@Schema(description = "收藏总数（company_id+user_id 全量计数；无收藏 0）", example = "1")
		public Long total_count;
	}
}
