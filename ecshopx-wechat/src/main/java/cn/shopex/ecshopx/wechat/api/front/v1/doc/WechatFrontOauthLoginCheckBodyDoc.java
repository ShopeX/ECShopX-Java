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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；oauth 登录校验请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则：query/form 同名键覆盖 body**。
 *
 * <p>读取 appid / code / token 三键：appid 缺失判定为 null/空串/字面 \"0\"（字符串不 trim，其它类型 trim 后判定）；
 * code 要求键存在且非 null 且 trim 后非空；token 缺省为空串。
 */
@Schema(
		name = "WechatFrontOauthLoginCheckBody",
		description = "oauth 登录校验请求体（appid/code/token；query/form 覆盖 body）")
public class WechatFrontOauthLoginCheckBodyDoc {

	@Schema(
			description = "小程序 appid（**必填**；null/空串/\"0\" → 嵌入 422「缺少参数，登录失败！」）",
			example = "wx1234567890abcdef")
	public Object appid;

	@Schema(
			description = "wx.login 的 code（**必填**；键缺失/为 null/trim 后空 → 嵌入 400 + 400001）",
			example = "081Kj0Ga1rXXXX")
	public Object code;

	@Schema(
			description = "授权码 token（可选，缺省空串；对应 Redis member:oauth:login:{token}）",
			example = "b1f2c3d4e5")
	public Object token;
}
