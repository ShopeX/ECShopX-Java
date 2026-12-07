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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；小程序 URL Link 响应（**非 ApiResult：{"data":{...}}，无 code/msg**，
 * wechat front WxappController.wxaUrlLink → WxappWxaUrlLinkService → WxaGenerateUrlLinkClient.generate）。
 *
 * <p>**data 是微信 generateUrlLink 响应 JSON 的整体透传**（Map）：
 * 已证键 **errcode / errmsg / url_link**（成功时 errcode=0、errmsg=ok，url_link 为 https://wxaurl.cn/... ）；
 * 微信返回的其它键原样保留。
 *
 * <p>appid 取公司 yykweishop 模板授权 appid 且必须已绑定，否则 422「没有绑定小程序」。
 *
 * <p>**副作用**：调用微信 generateUrlLink 接口（生成 URL Link 有微信侧配额）。
 */
@Schema(
		name = "WechatFrontWxaUrlLinkResp",
		description = "小程序 URL Link 响应（裸 {data}；data 为微信响应透传）")
public class WechatFrontWxaUrlLinkRespDoc {

	@Schema(
			description = "微信 generateUrlLink 响应透传（errcode/errmsg/url_link + 其它微信键）",
			example = "{\"errcode\":0,\"errmsg\":\"ok\",\"url_link\":\"https://wxaurl.cn/abcd1234\"}")
	public Map<String, Object> data;
}
