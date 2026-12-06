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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 心愿单列表成功信封（标准 ApiResult，front MembersController.getArticleFavList）。
 * 证据：{@code MemberArticleFavListService.getArticleFavList}——
 * **data 双形态**：本页无收藏记录（或 article_id 全 null）→ **data=[]（空数组，无 total_count/list 键）**；
 * 有记录 → data={total_count,list}（{@code ArticleListQueryService.listArticlesByIdsForMemberFav}：
 * total_count=**命中文章数**（非收藏总数；收藏的文章已删除则不计），list=文章行（created 倒序，≤100 行）+ isPraise）。
 * 只读（DB + Redis 点赞 HGET），无副作用；无业务失败分支。
 */
@Schema(name = "MembersFrontArticleFavListSuccessEnvelope")
public class MembersFrontArticleFavListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：本页无收藏 → []（空数组）；有收藏 → {total_count,list}",
			oneOf = {MembersFrontArticleFavListDataDoc.class})
	public Object data;

	@Schema(name = "MembersFrontArticleFavListData")
	public static class MembersFrontArticleFavListDataDoc {

		@Schema(description = "命中文章数（article_id IN 本页收藏 ids 的计数，**非收藏总数**；已删除文章不计）", example = "1")
		public Integer total_count;

		@Schema(description = "文章行数组（article.created 倒序，≤100 行；行键集见 MembersFrontArticleFavRow）")
		public List<MembersFrontArticleFavRowDoc> list;
	}
}
