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
 * 仅 OpenAPI 文档；短信模版详情成功信封（标准 ApiResult，SmsTemplateDetailService.getSmsTemplateDetail）。
 * data **三形态**：DB 命中 → 9 键（company_id/sms_type/tmpl_type/content/is_open（**字符串**）/tmpl_name/send_time_desc（解析对象或 null）/created/sign）；
 * DB 查无但内置默认命中 → 7 键（content/tmpl_type/sms_type/tmpl_name/send_time_desc/is_open（**Boolean**）/sign，**无 company_id/created**）；
 * 均查无 → **仅 1 键 sign**（不报错）。sign=sms_idiograph.idiograph（可 null）。
 * 非 OEM：Prism primeSession（失败 → 嵌入 403）；OEM 跳过。本地只读；GET 不触发 @ShopLog。
 * 方法级 @DingoResponse badRequest=**DINGO_400**。@Activated(routeAlias="Promotions.sms.template.detail")。
 */
@Schema(name = "PromotionsSmsTemplateDetailSuccessEnvelope")
public class PromotionsSmsTemplateDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "DB 行 / 默认模板行 / 仅 sign（三形态，见 PromotionsSmsTemplateDetailRow 与 PromotionsSmsTemplateDetailDefaultRow）",
			oneOf = {PromotionsSmsTemplateDetailRowDoc.class, PromotionsSmsTemplateDetailDefaultRowDoc.class})
	public Object data;
}
