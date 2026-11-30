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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取企业微信 oauth 登录链接成功信封，对应
 * {@code ApiResult.ok(Map.of("url", safeUrl))}：data 恒 1 键 url（服务返回 null 时为空串）。
 * URL 形如 https://open.weixin.qq.com/connect/oauth2/authorize?appid={corpid}&redirect_uri={回调基址?company_id=入参}
 * &response_type=code&scope=snsapi_base&state={company_id原值}#wechat_redirect；
 * 回调基址取 ecshopx.work-wechat.dis-workwechat-h5-auth-uri（DIS_WORKWECHAT_H5_AUTHURI，缺省空串）。
 */
@Schema(name = "CompanysOperatorWorkwechatAuthorizeurlSuccessEnvelope")
public class CompanysOperatorWorkwechatAuthorizeurlSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "授权链接（恒 1 键，CompanysOperatorWorkwechatAuthorizeurlData）")
	public CompanysOperatorWorkwechatAuthorizeurlDataDoc data;

	@Schema(name = "CompanysOperatorWorkwechatAuthorizeurlData")
	public static class CompanysOperatorWorkwechatAuthorizeurlDataDoc {

		@Schema(
				description = "企业微信网页授权链接（open.weixin.qq.com/connect/oauth2/authorize，scope=snsapi_base，"
						+ "state=company_id 原值，#wechat_redirect 结尾；服务返回 null 时为空串）",
				example = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=ww1234567890abcdef"
						+ "&redirect_uri=https%3A%2F%2Fh5.example.com%2Fworkwechat%3Fcompany_id%3D100"
						+ "&response_type=code&scope=snsapi_base&state=100#wechat_redirect")
		public String url;
	}
}