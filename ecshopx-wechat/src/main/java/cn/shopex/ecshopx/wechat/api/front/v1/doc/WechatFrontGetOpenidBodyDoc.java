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
 * 仅 OpenAPI 文档；openid 与 unionid 请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则：请求参数覆盖 body**（先放 body，再 putAll FlexibleHttpServletParameterMap，
 * 即 query/form 同名键胜出）。
 *
 * <p>**带 H5 claims 时本体被完全忽略**：直接用 claims.open_id / claims.unionid 返回。
 *
 * <p>缺失判定：null、空串或**字面 \"0\"** 视为缺失（不 trim）；非字符串值不算缺失。
 */
@Schema(
		name = "WechatFrontGetOpenidBody",
		description = "openid/unionid 请求体（appid/code；**query/form 同名键覆盖 body**）")
public class WechatFrontGetOpenidBodyDoc {

	@Schema(
			description = "小程序/公众号 appid（**无 claims 时必填**；null/空串/\"0\" → 嵌入 400「缺少appid」）",
			example = "wx1234567890abcdef")
	public Object appid;

	@Schema(
			description = "wx.login 返回的 code（**无 claims 时必填**；null/空串/\"0\" → 嵌入 400「缺少code」）",
			example = "081Kj0Ga1rXXXX0FkJGa1XXXXX1Kj0Gx")
	public Object code;
}
