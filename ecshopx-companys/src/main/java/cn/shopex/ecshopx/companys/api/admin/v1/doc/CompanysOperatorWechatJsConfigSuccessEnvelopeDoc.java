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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；前台获取 JsSDK 成功信封，对应
 * {@code ApiResult.ok(OfficialAccountDistributorJsSdkService.buildConfig(companyId, url))}：data 恒 8 键。
 * 公众号网页 JsSDK 配置（snsapi jsapi_ticket 签名）；jsApiList 恒 ["scanQRCode"]。
 */
@Schema(name = "CompanysOperatorWechatJsConfigSuccessEnvelope")
public class CompanysOperatorWechatJsConfigSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "JsSDK 配置（恒 8 键，CompanysOperatorWechatJsConfigData）")
	public CompanysOperatorWechatJsConfigDataDoc data;

	@Schema(name = "CompanysOperatorWechatJsConfigData")
	public static class CompanysOperatorWechatJsConfigDataDoc {

		@Schema(description = "beta 标记，恒 false", example = "false")
		public Boolean beta;

		@Schema(description = "debug 标记，恒 false", example = "false")
		public Boolean debug;

		@Schema(description = "JsAPI 列表，恒 [\"scanQRCode\"]")
		@ArraySchema(schema = @Schema(type = "string"))
		public List<Object> jsApiList;

		@Schema(description = "公众号 appid（authorized 取 authorizerAppid / direct 取 app_id）", example = "wx123")
		public String appId;

		@Schema(description = "随机串（16 位字母数字）", example = "aB3xY9kLmN2pQrSt")
		public String nonceStr;

		@Schema(description = "时间戳（Unix 秒）", example = "1700000000")
		public Long timestamp;

		@Schema(description = "当前页面 URL（入参 url 原样）", example = "https://h5.example.com/page?a=1")
		public String url;

		@Schema(description = "JsSDK 签名（sha1(jsapi_ticket&noncestr&timestamp&url)）", example = "e10adc3949ba59abbe56e057f20f883e")
		public String signature;
	}
}