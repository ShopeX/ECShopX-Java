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
 * 仅 OpenAPI 文档；短信账户信息成功信封（标准 ApiResult，SmsBasicService.getSmsBasic）。
 * data 恒 2 键：sms_remainder（Prism sms.newinfo 根对象透传，失败态 null）+ sms_buy_url（本地构造购买链接：
 * http://sms.shopex.cn/?ctl=sms&act=prdsList&source={urlencode(base64({"company_id":N,"shopexid":passport_uid}))}）。
 * 副作用：读 companys.passport_uid；Prism Redis 会话令牌校验/刷新（可能回写 access/refresh/forever token）；
 * 第三方 POST /smsv2/send（certi_app=sms.newinfo）、可能 /oauth/token、/auth/auth.gettoken。GET 不触发 @ShopLog。
 * @Activated(routeAlias="Promotions.sms.basic")。
 */
@Schema(name = "PromotionsSmsBasicSuccessEnvelope")
public class PromotionsSmsBasicSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public PromotionsSmsBasicDataDoc data;

	@Schema(name = "PromotionsSmsBasicData")
	public static class PromotionsSmsBasicDataDoc {

		@Schema(description = "Prism 短信账户/余额（sms.newinfo 根对象透传；响应空/非法/res=fail → null）")
		public PromotionsSmsBasicRemainderDoc sms_remainder;

		@Schema(description = "短信购买 URL（本地构造，source=urlencode(base64(JSON{company_id,shopexid}))）",
				example = "http://sms.shopex.cn/?ctl=sms&act=prdsList&source=eyJjb21wYW55X2lkIjoxLCJzaG9wZXhpZCI6Ijg4MTMwOTExMTkzODAifQ%3D%3D")
		public String sms_buy_url;
	}
}
