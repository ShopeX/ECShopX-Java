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
 * 仅 OpenAPI 文档；openid 与 unionid 响应（**非 ApiResult：控制器直接返回 {"data":{...}}，无 code/msg**，
 * wechat front WxappController.getUserOpentIdAndUnionid → WxappOpenIdUnionidService）。
 *
 * <p>**两条来源分支**：
 * <ul>
 *   <li>**请求带非空 H5 claims** → 直接取 claims.open_id / claims.unionid（**忽略 appid/code，不调微信**）</li>
 *   <li>无 claims → 校验 appid/code，按 appid 查 wechat_auth 的 authorizer_appsecret，
 *       调用微信 **jscode2session**（宽松客户端）取 openid/unionid</li>
 * </ul>
 *
 * <p>data 恒 2 键 {openid, unionid}，缺失一律空串（微信未返回 unionid 时即为空串）。
 *
 * <p>**副作用**：无 claims 分支会调用微信 jscode2session 接口；其余只读 DB。
 */
@Schema(
		name = "WechatFrontGetOpenidUnionidBody",
		description = "openid/unionid 响应（裸 {data}，无 code/msg；data 恒 2 键）")
public class WechatFrontGetOpenidUnionidBodyDoc {

	@Schema(description = "openid 与 unionid（恒 2 键）")
	public WechatFrontGetOpenidUnionidDataDoc data;

	@Schema(name = "WechatFrontGetOpenidUnionidData", description = "openid 与 unionid（2 键，缺失为空串）")
	public static class WechatFrontGetOpenidUnionidDataDoc {

		@Schema(description = "微信 openid（claims.open_id 或 jscode2session 返回；缺失 → 空串）", example = "oABC1234567890")
		public String openid;

		@Schema(description = "微信 unionid（claims.unionid 或 jscode2session 返回；**未绑定开放平台时为空串**）", example = "oUNION1234567890")
		public String unionid;
	}
}
