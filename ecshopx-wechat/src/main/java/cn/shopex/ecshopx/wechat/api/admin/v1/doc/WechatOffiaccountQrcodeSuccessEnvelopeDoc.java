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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公众号永久二维码成功信封（标准 ApiResult）。副作用：微信 qrcode/create 永久二维码写调用 + is_base64 时图片下载。
 * @Activated(routeAlias="wechat.wxa.codeunlimit")（**复用小程序码 alias，代码原样**）；类级 @AdminAuth+@ShopLog（类级无 @DingoResponse，方法级有）。
 */
@Schema(name = "WechatOffiaccountQrcodeSuccessEnvelope")
public class WechatOffiaccountQrcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（键集三态）")
	public WechatOffiaccountQrcodeDataDoc data;
}
