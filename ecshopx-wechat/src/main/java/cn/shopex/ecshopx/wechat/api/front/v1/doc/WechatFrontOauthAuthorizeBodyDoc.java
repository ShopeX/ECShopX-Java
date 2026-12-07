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
 * 仅 OpenAPI 文档；oauth 授权请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则：query/form 同名键覆盖 body**（先 body 后请求参数）。
 *
 * <p>**两条分支**：
 * <ul>
 *   <li>给了 openid 或 open_id（键存在且非 null）→ 直接用 open_id（空白时回落 openid），**不调微信**</li>
 *   <li>否则走换票：token/code/appid **三者只要有一个「键缺失或为 null」就报 422「授权失败」**
 *       （键存在且非 null 时即使空串也不触发该校验）；随后按 appid 查密钥调微信 jscode2session</li>
 * </ul>
 *
 * <p>**status 决定成功/失败落库**：真值（true / 非 0 数字 / 非空非 \"0\" 字符串）→ 授权成功流程；
 * 否则 → 授权失败流程（把 Redis 授权码状态置为 error）。
 */
@Schema(
		name = "WechatFrontOauthAuthorizeBody",
		description = "oauth 授权请求体（token/status/openid|open_id/appid/code；query/form 覆盖 body）")
public class WechatFrontOauthAuthorizeBodyDoc {

	@Schema(
			description = "授权码 token（**Redis 键 member:oauth:login:{token}**；换票分支必须给出该键且非 null）",
			example = "b1f2c3d4e5")
	public Object token;

	@Schema(
			description = "授权结果（**真值走成功流程**：true / 非 0 数字 / 非空非 \"0\" 字符串；否则走失败流程）",
			example = "true")
	public Object status;

	@Schema(description = "微信 openid（**给出即跳过换票**；与 open_id 二选一）", example = "oABC1234567890")
	public Object openid;

	@Schema(description = "微信 openid 别名（优先于 openid；空白时回落 openid）", example = "oABC1234567890")
	public Object open_id;

	@Schema(description = "小程序 appid（换票分支必须给出该键且非 null）", example = "wx1234567890abcdef")
	public Object appid;

	@Schema(description = "wx.login 的 code（换票分支必须给出该键且非 null）", example = "081Kj0Ga1rXXXX")
	public Object code;
}
