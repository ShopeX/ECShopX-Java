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
 * 仅 OpenAPI 文档；回调绑定授权请求体（@FlexibleBody(required=false) Map；query/表单参数与 body 恒合并，body 同名覆盖）。
 * auth_code：微信开放平台授权码（toString trim；交 queryAuthByAuthorizationCode 换取授权信息，无效 → 422「授权数据无效」）。
 * auth_type：可选 woa（须公众号）/wxa（须小程序），不符 → 422「请授权公众号账号」/「请授权小程序账号」；其他值不校验方向。未知键忽略。
 */
@Schema(name = "WechatBindBody")
public class WechatBindBodyDoc {

	@Schema(description = "微信授权码（trim 后换取授权信息；缺失/无效 → 422「授权数据无效」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "queryauthcode-demo")
	public String auth_code;

	@Schema(description = "授权方向（可选：woa 公众号 / wxa 小程序；与授权帐号类型不符 → 422）", example = "woa")
	public String auth_type;
}
