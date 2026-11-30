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
 * 仅 OpenAPI 文档；内购模版列表行（list 元素）。
 * 证据：{@code StoreHomePageService.toRowMap}（:252-268，13 键）；列类型取自 {@code StoreHomePage} 域 @MpField columnType。
 */
@Schema(name = "StoreHomePageListRow")
public class StoreHomePageListRowDoc {

	@Schema(description = "模版 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "门店 ID（0 表示商城）", example = "0")
	public Integer distributor_id;

	@Schema(description = "小程序模板名称（可空）", example = "默认模板", nullable = true)
	public String template_name;

	@Schema(description = "页面名称", example = "内购首页")
	public String page_name;

	@Schema(description = "页面描述", example = "企业内购门店首页")
	public String page_description;

	@Schema(description = "分享标题（可空）", example = "内购商城", nullable = true)
	public String page_share_title;

	@Schema(description = "分享描述（可空）", example = "专属内购优惠", nullable = true)
	public String page_share_desc;

	@Schema(description = "分享图片 URL（可空）", example = "https://cdn.example.com/share.jpg", nullable = true)
	public String page_share_imageUrl;

	@Schema(description = "是否开启（1 开启/0 关闭）", example = "1")
	public Integer is_open;

	@Schema(description = "关联小程序自定义页面 ID（可空）", example = "10", nullable = true)
	public Long weapp_customize_page_id;

	@Schema(description = "创建时间（Unix 秒，可空）", example = "1700000000", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可空）", example = "1700000000", nullable = true)
	public Integer updated;
}