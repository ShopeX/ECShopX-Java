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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；data.list——按 tmpl_type 分组的模板 Map（**键=分类名，值=模板行数组**）。
 * 键集证据 SmsDefaultTemplateRegistry（STANDARD 注册序）：vcode/trade/promotions/registration/merchant/adapay/member；
 * **OEM 数云用 SHUYUN 注册表（键集随该表）**。仅出现有模板的分类；数组元素=DB 覆盖行（8 键）或默认行（6 键）。
 * DB 侧仅取 company 前 100 行（created DESC）且仅内置模板名生效；DB 独有模板名不出现在列表。
 */
@Schema(name = "PromotionsSmsTemplateListGrouped")
public class PromotionsSmsTemplateListGroupedDoc {

	@Schema(description = "验证码类")
	@ArraySchema(schema = @Schema(oneOf = {PromotionsSmsTemplateListDbRowDoc.class, PromotionsSmsTemplateListDefaultRowDoc.class}))
	public java.util.List<Object> vcode;

	@Schema(description = "交易类")
	@ArraySchema(schema = @Schema(oneOf = {PromotionsSmsTemplateListDbRowDoc.class, PromotionsSmsTemplateListDefaultRowDoc.class}))
	public java.util.List<Object> trade;

	@Schema(description = "营销类")
	@ArraySchema(schema = @Schema(oneOf = {PromotionsSmsTemplateListDbRowDoc.class, PromotionsSmsTemplateListDefaultRowDoc.class}))
	public java.util.List<Object> promotions;

	@Schema(description = "报名类")
	@ArraySchema(schema = @Schema(oneOf = {PromotionsSmsTemplateListDbRowDoc.class, PromotionsSmsTemplateListDefaultRowDoc.class}))
	public java.util.List<Object> registration;

	@Schema(description = "商户类（SHUYUN 注册表）")
	@ArraySchema(schema = @Schema(oneOf = {PromotionsSmsTemplateListDbRowDoc.class, PromotionsSmsTemplateListDefaultRowDoc.class}))
	public java.util.List<Object> merchant;

	@Schema(description = "支付类")
	@ArraySchema(schema = @Schema(oneOf = {PromotionsSmsTemplateListDbRowDoc.class, PromotionsSmsTemplateListDefaultRowDoc.class}))
	public java.util.List<Object> adapay;

	@Schema(description = "会员类")
	@ArraySchema(schema = @Schema(oneOf = {PromotionsSmsTemplateListDbRowDoc.class, PromotionsSmsTemplateListDefaultRowDoc.class}))
	public java.util.List<Object> member;
}
