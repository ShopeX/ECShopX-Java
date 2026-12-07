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
 * 仅 OpenAPI 文档；oauth 校验响应（**非 ApiResult：{"data":{...}}，无 code/msg**，
 * wechat front WxappController.validOauthLogin → MemberWxappOauthLoginAuthorizeService.validOauthLogin）。
 *
 * <p>数据源 **Redis member:oauth:login:{token}**（token 为 null 时用空串拼键）。
 *
 * <p>**status 状态机与文案**（status/msg 恒在，**token 仅 status=2 时出现**）：
 * <ul>
 *   <li>**0** 扫码登录失败，请刷新重试或选择其他登录方式（待扫码且未过期）</li>
 *   <li>**1** 扫描成功（已扫码待确认）</li>
 *   <li>**2** 登录成功（**附 token**：Redis 中的登录 JWT；缺失时为 null）</li>
 *   <li>**3** 未授权登录（授权失败落库）</li>
 *   <li>**4** 验证过期（**仅当已过 exp 且状态仍为 0**）</li>
 *   <li>**5** 二维码信息出错（键缺失/空白/非法 JSON/缺 status 或 exp/exp 不可解析/未知状态）</li>
 * </ul>
 *
 * <p>**本端点不抛业务错误**：所有异常路径都落到 status=5 的成功响应。
 *
 * <p>副作用：无（只读 Redis）。
 */
@Schema(
		name = "WechatFrontOauthValidBody",
		description = "oauth 校验响应（裸 {data:{status,msg[,token]}}，无 code/msg 外层）")
public class WechatFrontOauthValidBodyDoc {

	@Schema(description = "扫码登录状态（status/msg 恒在；token 仅 status=2）")
	public WechatFrontOauthValidDataDoc data;

	@Schema(name = "WechatFrontOauthValidData", description = "扫码登录状态（2 固定键 + 条件 token）")
	public static class WechatFrontOauthValidDataDoc {

		@Schema(
				description = "状态码（0 待扫码 / 1 已扫码 / 2 登录成功 / 3 未授权 / 4 已过期 / 5 二维码信息出错）",
				example = "2",
				allowableValues = {"0", "1", "2", "3", "4", "5"})
		public Integer status;

		@Schema(
				description = "状态文案（与 status 一一对应，见类注释）",
				example = "登录成功",
				allowableValues = {
					"扫码登录失败，请刷新重试或选择其他登录方式", "扫描成功", "登录成功",
					"未授权登录", "验证过期", "二维码信息出错"
				})
		public String msg;

		@Schema(
				description = "**条件键（仅 status=2）**：登录 JWT（Redis 中缺失时为 null）",
				example = "eyJhbGciOiJIUzI1NiJ9.example.token",
				nullable = true)
		public String token;
	}
}
