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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；侧边栏设置成功信封（**标准 ApiResult**，theme front
 * PagesSideBarController.getPagesSideBar → PagesSideBarWxappSidebarInfoService.getPagesSideBar）。
 *
 * <p>**data 双形态**：命中 → **9 键对象**；查无 → **空数组 []**。
 *
 * <p>匹配：company_id 相等 + **regionauth_id 按传入标量做 SQL 等值比较**（未传时用 long 0；
 * 传了则原样字符串进 SQL，非数字由数据库比较规则决定，通常无命中）+ disabled=false +
 * **pages LIKE %,{page_type},%**（逗号包围精确成员匹配，%/_/\\ 已转义），LIMIT 1。
 *
 * <p>**与后管 getInfo 的差异**：本端点 **pages 为 DB 字符串原值**（后管会拆成数组），且多输出 created/updated。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ThemeFrontSideBarInfoSuccessEnvelope",
		description = "侧边栏设置成功信封（标准 ApiResult；data 为 9 键对象或空数组 []）")
public class ThemeFrontSideBarInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "侧边栏配置（命中 → 9 键对象；查无 → **空数组 []**）",
			oneOf = {ThemeFrontSideBarInfoDataDoc.class, List.class})
	public Object data;

	@Schema(name = "ThemeFrontSideBarInfoData", description = "侧边栏配置行（恒 9 键）")
	public static class ThemeFrontSideBarInfoDataDoc {

		@Schema(description = "侧边栏 ID", example = "12")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "区域 ID（DB 原值）", example = "0")
		public Long regionauth_id;

		@Schema(description = "名称", example = "首页侧边栏")
		public String name;

		@Schema(
				description = "关联页面（**DB 逗号串原值，本端点不拆数组**）",
				example = ",index,goods_detail,")
		public String pages;

		@Schema(description = "是否禁用（**本端点只查 false**；null 归一 false）", example = "false")
		public Boolean disabled;

		@Schema(
				description = "设置 JSON 文本（原样，可 null）",
				example = "{\"items\":[{\"text\":\"客服\",\"type\":\"contact\"}]}",
				nullable = true)
		public String setting;

		@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1764892800", nullable = true)
		public Integer updated;
	}
}
