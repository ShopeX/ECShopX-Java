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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新短信模版请求体（@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。upsert 语义：DB 行存在 → UPDATE；查无 → 按内置默认模板注册表 INSERT（再查无 → 422「未知短信模板」）。
 */
@Schema(name = "PromotionsSmsTemplateUpdateBody")
public class PromotionsSmsTemplateUpdateBodyDoc {

	@Schema(description = "模板名（**必填非空**；否则嵌入 422「短信模板名称必填」；按 company_id+tmpl_name 定位；"
			+ "查无回退内置默认模板注册表（trade_pay_success 等），再查无 → 422「未知短信模板」）",
			example = "trade_pay_success", requiredMode = Schema.RequiredMode.REQUIRED)
	public String template_name;

	@Schema(description = "开关（**键缺省/null → \"false\"**；Boolean/Number≠0 → true・false；字符串 true/1（忽略大小写）→ true、false/0/空 → false；"
			+ "**其他字符串原样落库**（如 on）；每次更新均写 is_open）", example = "true")
	public Object is_open;

	@Schema(description = "模板内容（可选；**effectiveTruthy 门槛**：null/false/0/\"0\"/空串 → 忽略不更新；truthy 时 trim 后 "
			+ "**1～500 字**（codePoint）否则嵌入 422「模板内容有效长度1-500个字符」；INSERT 缺省用默认模板内容）",
			example = "您已支付{{支付金额}}元，支付时间{{支付时间}}。")
	public Object content;
}
