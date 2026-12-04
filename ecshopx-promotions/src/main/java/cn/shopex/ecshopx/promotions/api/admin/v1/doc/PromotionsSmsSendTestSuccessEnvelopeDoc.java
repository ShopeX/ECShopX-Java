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
 * 仅 OpenAPI 文档；测试短信成功信封（标准 ApiResult，SmsSendTestService.sendSmsTest → postNoticeSmsInternal）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用：读 sms_idiograph 签名（未设置 → 嵌入 400）+ sms_template/默认注册表（smsType/remark）+ companys.passport_uid（shopId）；
 * **第三方数云网关 POST /captcha/1.0/sms/send**（smsType=NOTICE（notice/其他）或 MARKETING（fan-out）；未配置 → 嵌入 403「短信网关无有效响应」；
 * code!=0 → 嵌入 403 message 透传/「短信发送失败」）；无本地写库。POST 触发 @ShopLog。
 * 方法级 @DingoResponse badRequest=**DINGO_400**（BadRequest 默认嵌入 400）。@Activated(routeAlias="Promotions.sms.send.test")。
 */
@Schema(name = "PromotionsSmsSendTestSuccessEnvelope")
public class PromotionsSmsSendTestSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsSmsSendTestDataDoc data;

	@Schema(name = "PromotionsSmsSendTestData")
	public static class PromotionsSmsSendTestDataDoc {

		@Schema(description = "发送成功，恒 true", example = "true")
		public Boolean status;
	}
}
