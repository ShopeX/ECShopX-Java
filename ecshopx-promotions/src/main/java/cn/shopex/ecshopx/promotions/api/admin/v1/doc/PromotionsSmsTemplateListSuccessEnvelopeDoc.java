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
 * 仅 OpenAPI 文档；短信模版列表成功信封（标准 ApiResult，SmsTemplateListService.getSmsTemplateList）。
 * data 恒 1 键 list（按 tmpl_type 分组 Map，见 PromotionsSmsTemplateListGrouped）。无分页/total。
 * 非 OEM：Prism primeSession（失败 → 嵌入 403）；OEM 跳过。本地只读（前 100 行 created DESC）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="Promotions.sms.templates.list")。
 */
@Schema(name = "PromotionsSmsTemplateListSuccessEnvelope")
public class PromotionsSmsTemplateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsSmsTemplateListDataDoc data;

	@Schema(name = "PromotionsSmsTemplateListData")
	public static class PromotionsSmsTemplateListDataDoc {

		@Schema(description = "按模板分类分组（键=vcode/trade/promotions/registration/merchant/adapay/member）")
		public PromotionsSmsTemplateListGroupedDoc list;
	}
}
