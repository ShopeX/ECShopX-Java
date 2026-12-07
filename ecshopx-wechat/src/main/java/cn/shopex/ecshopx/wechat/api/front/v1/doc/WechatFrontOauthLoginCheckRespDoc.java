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
 * 仅 OpenAPI 文档；oauth 登录校验响应（**非 ApiResult：{"data":{"status":bool}}，无 code/msg**，
 * wechat front WxappController.checkOauthLogin → WxappOauthLoginAuthorizeService.checkOauthLogin）。
 *
 * <p>**status 为真实布尔结果**（与 authorize 端点恒 true 不同）：
 * 由 accessTokenSweep 决定 —— 按 openid 查到的 unionid 为空、或该 unionid 无会员关联 → **false**；
 * 否则把 Redis 授权码状态从 0（待扫码）置为 1（已扫码）并写入 union_id → **true**。
 *
 * <p>**副作用**：调用微信 jscode2session；更新 Redis member:oauth:login:{token}（保留 TTL）；只读 wechat_users / members_associations。
 */
@Schema(
		name = "WechatFrontOauthLoginCheckResp",
		description = "oauth 登录校验响应（裸 {data:{status}}，status 为真实布尔）")
public class WechatFrontOauthLoginCheckRespDoc {

	@Schema(description = "校验结果包装（恒 1 键）")
	public WechatFrontOauthLoginCheckRespDataDoc data;

	@Schema(name = "WechatFrontOauthLoginCheckRespData", description = "校验结果（status 恒在）")
	public static class WechatFrontOauthLoginCheckRespDataDoc {

		@Schema(
				description = "是否已扫码登记（**true=状态置为已扫码；false=无 unionid 或无会员关联**）",
				example = "true")
		public Boolean status;
	}
}
