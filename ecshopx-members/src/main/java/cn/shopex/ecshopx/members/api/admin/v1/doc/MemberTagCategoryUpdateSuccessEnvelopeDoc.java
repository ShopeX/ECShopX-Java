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
 * 仅 OpenAPI 文档；更新标签分类成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * TagsCategoryController.updateTagsCategory:423）。data 为更新后回读行（恒 6 键，见 MemberTagCategoryUpdateRow）。
 * 证据：{@code TagsCategoryCreateService.updateTagsCategory}（:88-140）——分类查无 → 422「未查询到更新数据」；
 * UPDATE members_tags_category（category_name/updated，sort 仅在请求且可解析时更新）；
 * relTagIds 显式非空 → UPDATE members_tags.category_id（仅本公司；超 int → 422；DB 异常 → 422 具体原因或缺省「未查询到更新数据」）；
 * 回读缺失 → 422「未查询到更新数据」。**方法无 @Transactional（两步更新非原子）**；主更新 DB 异常未捕获 → 真实 500。
 * @Activated(routeAlias="member.tagcategory.update")。
 */
@Schema(name = "MemberTagCategoryUpdateSuccessEnvelope")
public class MemberTagCategoryUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后标签分类行（恒 6 键；category_id/company_id 为字符串）")
	public MemberTagCategoryUpdateRowDoc data;
}