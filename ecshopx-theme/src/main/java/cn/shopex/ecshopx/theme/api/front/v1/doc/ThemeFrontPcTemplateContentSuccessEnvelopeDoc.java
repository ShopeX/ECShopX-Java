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

/**
 * 仅 OpenAPI 文档；PC 模板内容成功信封（**标准 ApiResult**，theme front
 * PcTemplateController.getTemplateContent → PcTemplateGetDecorationContentService.getDecorationContent(seedIfMissing=false)）。
 *
 * <p>**data 恒 3 键 {id, name, config}**：
 * <ul>
 *   <li>**id**：命中时为内容 ID 的**字符串形式**；**空态为数字 0**（类型不一致，来自 resolveContentId）</li>
 *   <li>name：内容行 name（null → 空串）</li>
 *   <li>config：**params 文本经存储 URL 归一化后的字符串**（把存储域名改写为当前站点 origin；空白原样）</li>
 * </ul>
 *
 * <p>**空态 {id:0,name:"",config:""}** 出现在：模板查无 / 内容行查无 /
 * theme_pc_template_id 或 custom 的 page_id 非正整数 / header|footer 内容行查无。
 * **前台 GET 从不写库**（seedIfMissing=false，与后管编辑器不同）。
 *
 * <p>模板选择：显式 theme_pc_template_id 优先；否则 custom 用 page_id 当模板 ID；
 * 否则按 page_type（**home → index**）+ status=1 + distributor_id 匹配，均要求未删除，按模板 ID 升序取一条。
 * 内容行优先取 **params 含 DSL 标记 ECX_SP_WEB_DECORATION_DSL_V1** 的一行，否则取最小内容 ID。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读；方法虽标注 @Transactional 但前台分支不写入）。
 */
@Schema(
		name = "ThemeFrontPcTemplateContentSuccessEnvelope",
		description = "PC 模板内容成功信封（标准 ApiResult；data 恒 3 键，空态 id 为数字 0）")
public class ThemeFrontPcTemplateContentSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "装修内容（恒 3 键）")
	public ThemeFrontPcTemplateContentDataDoc data;

	@Schema(name = "ThemeFrontPcTemplateContentData", description = "装修内容（id/name/config）")
	public static class ThemeFrontPcTemplateContentDataDoc {

		@Schema(
				description = "内容 ID（**命中为字符串**如 \"3001\"；**空态为数字 0**）",
				oneOf = {String.class, Integer.class},
				example = "3001")
		public Object id;

		@Schema(description = "内容名称（header/footer 为同名；页面内容通常为空串；null → 空串）", example = "header")
		public String name;

		@Schema(
				description = "装修配置 JSON **字符串**（存储 URL 已归一为当前站点 origin；空态为空串）",
				example = "{\"marker\":\"ECX_SP_WEB_DECORATION_DSL_V1\",\"components\":[]}")
		public String config;
	}
}
