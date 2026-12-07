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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；模板详情成功信封（**标准 ApiResult**，theme front
 * PagesTemplateController.detail → PagesTemplateFrontDetailService.detail）。
 *
 * <p>**data 双形态**：
 * <ul>
 *   <li>**空数组 []** —— 公司无模板设置行或 index_type 为 0/null；或按条件查不到模板且未显式传 pages_template_id</li>
 *   <li>**对象** —— **list/config 恒在**；**tab_bar / tab_bar_lang 为条件键**
 *       （按 (company_id, 解析出的模板 ID) 查到设置行且 tab_bar 非 null 才有 tab_bar；
 *       非默认语种且语言分表 tab_bar 非宽松空时才有 tab_bar_lang，此时 tab_bar 显示分表值）</li>
 * </ul>
 *
 * <p>config = list 中 params 同时含 name 与 base 的组件的 **params 深拷贝**，再经 templateFilter
 * （coupon 组件补 data、过滤 voucher_package）；**顺序与 list 一致**。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "ThemeFrontPagesTemplateDetailSuccessEnvelope",
		description = "模板详情成功信封（标准 ApiResult；data 为对象或空数组 []）")
public class ThemeFrontPagesTemplateDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "模板装修数据（命中 → 对象；无设置/无模板 → **空数组 []**）",
			oneOf = {ThemeFrontPagesTemplateDetailDataDoc.class, List.class})
	public Object data;
}
