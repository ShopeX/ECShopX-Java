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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；店铺模板详情成功信封（**标准 ApiResult**，theme front
 * PagesTemplateController.shopDetail → PagesTemplateFrontShopDetailService.shopDetail）。
 *
 * <p>**与 /detail 的三处关键差异**：
 * <ul>
 *   <li>**查无模板或模板 ID ≤0 时 data = {list:"", config:""}（空字符串，不是空数组）**</li>
 *   <li>**config 是 params 的原引用（非深拷贝），且不经 templateFilter**</li>
 *   <li>组件构建走**无分页重载**：user_id/distributor_id/e_activity_id 恒 0，page=1、page_size=int 上限；
 *       **不做 templateHandler（seletedTags 不覆写）**；tab_bar 直接取设置行主表值（**无语言分表覆盖、无 tab_bar_lang**）</li>
 * </ul>
 *
 * <p>模板解析：weapp_pages 为 index 时按 **distributor_index** 查；先查门店模板
 * （distributor_id=请求值），查无再回落平台模板（regionauth_id=门店行的区域、distributor_id=0）；
 * 均要求 status=1 且未删除。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "ThemeFrontPagesTemplateShopDetailSuccessEnvelope",
		description = "店铺模板详情成功信封（标准 ApiResult；无模板时 list/config 为空字符串）")
public class ThemeFrontPagesTemplateShopDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "店铺装修数据（list/config 恒在；tab_bar 条件键）")
	public ThemeFrontPagesTemplateShopDetailDataDoc data;

	@Schema(
			name = "ThemeFrontPagesTemplateShopDetailData",
			description = "店铺装修数据（tab_bar 条件键；list/config 恒在，无模板时为空字符串）")
	public static class ThemeFrontPagesTemplateShopDetailDataDoc {

		@Schema(
				description = "**条件键**：底部导航配置 JSON 字符串（按 (company_id, 模板 ID) 查到设置行才有；"
						+ "**主表原值，null 归一空串；本端点不做语言分表覆盖**）",
				example = "{\"list\":[{\"text\":\"首页\",\"pagePath\":\"/pages/index\"}]}")
		public String tab_bar;

		@Schema(
				description = "装修组件行（**无模板/模板 ID≤0 时为空字符串 \"\"**，不是 []）",
				oneOf = {ThemeFrontPagesTemplateComponentDoc[].class, String.class})
		public Object list;

		@Schema(
				description = "组件 params **原引用**数组（仅 params 同时含 name 与 base 的组件；"
						+ "**无模板时为空字符串 \"\"**）",
				oneOf = {ThemeFrontPagesTemplateParamsDoc[].class, String.class})
		public Object config;
	}

}
