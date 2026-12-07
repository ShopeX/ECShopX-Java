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
 * 仅 OpenAPI 文档；PC 登录二维码响应（**非 ApiResult：{"data":{...}}，无 code/msg**，
 * wechat front QrcodeController.getPcLoginQrcode → PcLoginQrcodeService.getPcLoginQrcode）。
 *
 * <p>data 恒 2 键：**base64Image**（**data:image/jpg;base64,** 前缀 + 微信小程序码字节）与
 * **access_token**（Hashids(当前秒, 12) 编码的自增序号，即后续 oauth 校验/授权用的 token）。
 *
 * <p>小程序码 scene 为 cid={company_id}&t={token}，page 固定 others/pages/auth/index；
 * appid 取公司 yykweishop 模板的授权 appid（缺失 → 422「没有开通小程序」）。
 *
 * <p>**副作用**：Redis 自增 member:oauth:login:times:{秒}（TTL 60s）；
 * 写 member:oauth:login:{token} = {exp,time,status:0}，**TTL 缺省 3720s**
 * （配置 ecshopx.wechat.pc-wxcode-login-seconds>0 时 exp 与 TTL 均取该值，缺省 exp=now+120）；
 * **调用微信 getwxacodeunlimit 接口**。
 */
@Schema(
		name = "WechatFrontPcLoginQrcodeBody",
		description = "PC 登录二维码响应（裸 {data:{base64Image,access_token}}，无 code/msg）")
public class WechatFrontPcLoginQrcodeBodyDoc {

	@Schema(description = "二维码与登录令牌（恒 2 键）")
	public WechatFrontPcLoginQrcodeDataDoc data;

	@Schema(name = "WechatFrontPcLoginQrcodeData", description = "二维码与登录令牌（2 键）")
	public static class WechatFrontPcLoginQrcodeDataDoc {

		@Schema(
				description = "小程序码图片（**data:image/jpg;base64,** 前缀 + Base64 字节）",
				example = "data:image/jpg;base64,iVBORw0KGgoAAAANSUhEUgAA")
		public String base64Image;

		@Schema(
				description = "登录令牌（Hashids 12 位；后续 oauthlogin/oauth 校验/授权均用此 token）",
				example = "aB3dEfGhIjKl")
		public String access_token;
	}
}
