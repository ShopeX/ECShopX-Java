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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新内购模版请求体（{@code @FlexibleBody(required=false) Map}，仅取 UPDATE_FIELD_KEYS 7 键，其余忽略；**部分更新**，仅 present 键生效）。
 * 证据：{@code StoreHomePageAdminController.update}（:123-137）pickFields(merged, UPDATE_FIELD_KEYS) →
 * {@code StoreHomePageService.updateRow}（:137-191）：page_name/page_description 若 present 且空白 → 422「页面名称不能为空」/「页面描述不能为空」；
 * is_open 归一（normalizeIsOpen）；其余键 present 即更新。模版不存在/越权 → 422「未查询到数据」。
 * company_id/门店 ID 由 JWT/鉴权注入（非请求字段）。双通道：同名 query 与 body 等价（mergeInputLikeFlexibleResolver，query 覆盖 body）。
 */
@Schema(
		name = "StoreHomePageUpdateBody",
		description = "更新内购模版请求体（部分更新，7 键均可选、仅 present 生效；page_name/page_description present 时不可空白）")
public class StoreHomePageUpdateBodyDoc {

	@Schema(description = "小程序模板名称（可选；present 即更新）", example = "默认模板", nullable = true)
	public String template_name;

	@Schema(description = "页面名称（可选；present 且空白 → 422「页面名称不能为空」）", example = "内购首页", nullable = true)
	public String page_name;

	@Schema(description = "页面描述（可选；present 且空白 → 422「页面描述不能为空」）", example = "企业内购门店首页", nullable = true)
	public String page_description;

	@Schema(description = "分享标题（可选，可空）", example = "内购商城", nullable = true)
	public String page_share_title;

	@Schema(description = "分享描述（可选，可空）", example = "专属内购优惠", nullable = true)
	public String page_share_desc;

	@Schema(description = "分享图片 URL（可选，可空）", example = "https://cdn.example.com/share.jpg", nullable = true)
	public String page_share_imageUrl;

	@Schema(
			description = "是否开启（可选；present 时归一：null→true，boolean false 或字符串 \"false\"/\"0\" → false，其余 → true）",
			example = "1")
	public Object is_open;
}