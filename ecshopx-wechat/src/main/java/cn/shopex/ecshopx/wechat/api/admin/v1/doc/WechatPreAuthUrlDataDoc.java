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
 * 仅 OpenAPI 文档；预授权 URL data（恒 1 键 url:String）。
 * callback_url null → url 空串；任何异常（pre_auth_code 获取/component appid）→ **url 空串（静默仍 200）**。
 * url = https://mp.weixin.qq.com/cgi-bin/componentloginpage?component_appid=…&pre_auth_code=…&redirect_uri={callback_url 原样}。
 */
@Schema(name = "WechatPreAuthUrlData")
public class WechatPreAuthUrlDataDoc {

	@Schema(description = "微信开放平台预授权页 URL（callback_url null/异常 → 空串）", example = "https://mp.weixin.qq.com/cgi-bin/componentloginpage?component_appid=wxcomponentdemo&pre_auth_code=preauthcode-demo&redirect_uri=https://admin.example.com/wechat/callback")
	public String url;
}
