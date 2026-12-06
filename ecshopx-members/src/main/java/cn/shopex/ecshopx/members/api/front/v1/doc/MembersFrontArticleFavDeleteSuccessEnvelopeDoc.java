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
 * 仅 OpenAPI 文档；H5 心愿单删除成功信封（标准 ApiResult，front MembersController.deleteArticleFav）。
 * 证据：{@code MemberArticleFavRemoveService.deleteArticleFav}——按 company_id+user_id+article_id
 * 删除 member_article_fav（幂等，0 行命中不报错）→ 控制器恒 data={status:true}（1 键，Boolean）。
 * 失败均为嵌入信封（MembersFrontArticleFavDeleteBizFailEnvelope）或真实 401/403。
 */
@Schema(name = "MembersFrontArticleFavDeleteSuccessEnvelope")
public class MembersFrontArticleFavDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MembersFrontArticleFavDeleteDataDoc data;

	@Schema(name = "MembersFrontArticleFavDeleteData")
	public static class MembersFrontArticleFavDeleteDataDoc {

		@Schema(description = "恒 true（幂等删除，无收藏记录也返回 true）", example = "true")
		public Boolean status;
	}
}
