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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新侧边栏成功行（PagesSideBarColumnNamesDataMapper 恒 7 键；**pages 为存储原样逗号串**，与详情接口不同不拆数组；
 * 不含 created/updated）。regionauth_id null→0；disabled null→false。
 */
@Schema(name = "ThemeSideBarUpdateRow")
public class ThemeSideBarUpdateRowDoc {

	@Schema(description = "侧边栏ID", example = "12")
	public Long id;

	@Schema(description = "公司ID（JWT 值）", example = "1")
	public Long company_id;

	@Schema(description = "区域ID（null→0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "名称（trim 后）", example = "首页侧边栏（改）")
	public String name;

	@Schema(description = "关联页面（**存储原样**：数组入参 → 「,index,goods_detail,」；字符串入参原样）", example = ",index,goods_detail,")
	public String pages;

	@Schema(description = "是否禁用（null→false）", example = "false")
	public Boolean disabled;

	@Schema(description = "设置 JSON 文本（原样，可 null）", example = "{\"items\":[{\"text\":\"客服\",\"type\":\"contact\"}]}")
	public String setting;
}
