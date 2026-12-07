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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；PC 头尾部成功信封（**标准 ApiResult**，theme front
 * PcTemplateController.getHeaderOrFooter → PcTemplateGetHeaderOrFooterService.getHeaderOrFooter）。
 *
 * <p>**data 双形态**：命中 → **10 键对象**（8 列 + 恒追加 name_lang/params_lang）；
 * **查无 → 空数组 []**；**显式传入非数字 company_id 也直接返回 []**（不报错）。
 *
 * <p>匹配口径：先按请求语言在 outside 语言分表里对 name 做 **LIKE %page_name%** 得到 ID 集合，
 * 命中则按 ID 集合取最小 ID 一行；无命中则回落主表 **name 精确等于 page_name**；均按内容 ID 升序 LIMIT 1。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "ThemeFrontPcHeaderOrFooterSuccessEnvelope",
		description = "PC 头尾部成功信封（标准 ApiResult；data 为 10 键对象或空数组 []）")
public class ThemeFrontPcHeaderOrFooterSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "头尾配置行（命中 → 10 键；查无或非数字 company_id → **空数组 []**）",
			oneOf = {ThemeFrontPcHeaderOrFooterDataDoc.class, List.class})
	public Object data;

	@Schema(name = "ThemeFrontPcHeaderOrFooterData", description = "PC 头尾配置行（8 列 + name_lang/params_lang）")
	public static class ThemeFrontPcHeaderOrFooterDataDoc {

		@Schema(description = "内容行ID", example = "3001")
		public Long theme_pc_template_content_id;

		@Schema(description = "公司ID", example = "1")
		public Long company_id;

		@Schema(description = "模板 ID（头尾行通常为 0）", example = "0")
		public Long theme_pc_template_id;

		@Schema(description = "名称（**请求语言分表非空值覆盖**；匹配为 LIKE 包含，可能命中其它名称）", example = "header")
		public String name;

		@Schema(description = "装修配置 JSON 文本（语言覆盖）",
				example = "{\"marker\":\"ECX_SP_WEB_DECORATION_DSL_V1\",\"components\":[]}")
		public String params;

		@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
		public Integer updated;

		@Schema(description = "排序", example = "0")
		public Integer sort_by;

		@Schema(description = "名称语言映射（**恒追加**，单键 {规范化语言: 生效文本}；无译文用基表值）", example = "{\"zh-CN\":\"header\"}")
		public java.util.Map<String, Object> name_lang;

		@Schema(description = "配置语言映射（**恒追加**，单键；无译文用基表值）", example = "{\"zh-CN\":\"{}\"}")
		public java.util.Map<String, Object> params_lang;
	}
}
