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
 * 仅 OpenAPI 文档；会员标签详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * MemberTagsController.getTagsInfo，ApiResult&lt;Object&gt;）。data 为标签行（恒 19 键，复用 MemberTagListRow）。
 * 证据：{@code MemberTagsListService.getTagsInfo}（:71-98）——applyDetailScope（company_id+tag_id AND
 * （distributor_id=JWT OR tag_kind=system））命中 → toSnakeTagRow + applyListLang（FIELDS=tag_name/description
 * 按请求语言覆盖）+ selectLiveMemberCountByTagIds 实时会员数覆盖 self_tag_count。
 * 查无（含 tag_id 非数字/≤0 回落 0、他公司、他分销商非系统标签）→ 空形态（见 MemberTagDetailEmptyEnvelope，data=[]）。
 * 语言由 CountryCodeLocaleFilter（query country_code 优先，回落 Accept-Language）→ RequestLangTag.current。
 * 本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="member.tag.get")。
 */
@Schema(name = "MemberTagDetailSuccessEnvelope")
public class MemberTagDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "标签详情行（恒 19 键；tag_name/description 可被请求语言切片覆盖；self_tag_count 为实时会员数）")
	public MemberTagListRowDoc data;
}