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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除标签分类成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status",Boolean.TRUE))}，
 * TagsCategoryController.deleteTagsCategory:226-243）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code TagsCategoryCreateService.deleteTagsCategory}（:142-164，@Transactional）——先 DELETE tags_category
 * （company_id+category_id），再查分类下标签数（members_tags count>0 → 422「删除失败,该分类下已有标签」并回滚，分类保留）；
 * 分类不存在 → 幂等成功；categoryId 超 int 范围（Math.toIntExact）→ 422「未查询到更新数据」并回滚。
 * path category_id 经 LeadingNumberParser.parseAsLong（前导数字段；无数字 → 0；超 long → MAX/MIN）。
 * 失败（均嵌入 422）：分类Id必填 / 缺少企业id（防御分支）/ 未查询到更新数据 / 删除失败,该分类下已有标签。
 * 副作用：DELETE tags_category；不修改 members_tags。@Activated(routeAlias="member.tagcategory.delete")。
 */
@Schema(name = "MemberTagCategoryDeleteSuccessEnvelope")
public class MemberTagCategoryDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MemberTagCategoryDeleteDataDoc data;

	@Schema(name = "MemberTagCategoryDeleteData")
	public static class MemberTagCategoryDeleteDataDoc {

		@Schema(description = "删除状态（固定布尔 true；分类不存在亦幂等返回 true）", example = "true")
		public Boolean status;
	}
}