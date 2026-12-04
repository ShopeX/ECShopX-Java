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
 * 仅 OpenAPI 文档；短信签名查询成功信封（标准 ApiResult，SmsSignQueryService.getSmsSign）。
 * data 恒 1 键 sign（sms_idiograph.idiograph 原样，未设置 → null）。
 * 非 OEM（ecshopx.request-field.oem-shuyun 非真）：读 companys.passport_uid + Prism primeSession（Redis 令牌校验/刷新，
 * 可能第三方 /oauth/token；失败 → 嵌入 403）；OEM 数云跳过 Prism。本地只读 sms_idiograph 单行。GET 不触发 @ShopLog。
 * @Activated(routeAlias="Promotions.sms.sign.get")。
 */
@Schema(name = "PromotionsSmsSignGetSuccessEnvelope")
public class PromotionsSmsSignGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsSmsSignGetDataDoc data;

	@Schema(name = "PromotionsSmsSignGetData")
	public static class PromotionsSmsSignGetDataDoc {

		@Schema(description = "短信签名（sms_idiograph.idiograph DB 原样；未设置 → null；发送时包裹【】）", example = "示例商城")
		public String sign;
	}
}
