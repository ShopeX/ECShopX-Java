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
 * 仅 OpenAPI 文档；标签分类详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * TagsCategoryController.getTagsCategoryInfo:472-482，ApiResult&lt;Object&gt;）。data 为分类行（恒 6 键，见 MemberTagCategoryDetailRow）。
 * 证据：{@code TagsCategoryListService.getTagsCategoryInfo}（:37-63）——path category_id trim 后严格 Long.parseLong，
 * 空白/非数字 → List.of()；selectOne（company_id+category_id）查无 → List.of()（空形态见 MemberTagCategoryDetailEmptyEnvelope，data=[]）。
 * 本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="member.tagcategory.get")。
 */
@Schema(name = "MemberTagCategoryDetailSuccessEnvelope")
public class MemberTagCategoryDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "标签分类详情行（恒 6 键；category_id/company_id 为 JSON number）")
	public MemberTagCategoryDetailRowDoc data;
}