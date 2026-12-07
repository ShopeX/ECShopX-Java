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
 * 仅 OpenAPI 文档；小程序 URL Scheme 响应（**非 ApiResult：{"data":{...}}，无 code/msg**，
 * wechat front WxappController.wxaUrlSchema → WxappWxaUrlSchemeService → WxaGenerateUrlSchemeClient.generate）。
 *
 * <p>**data 是微信 generateScheme 响应 JSON 的整体透传**：已证键 **errcode / errmsg / openlink**
 * （成功 errcode=0、errmsg=ok，openlink 形如 weixin://dl/business/?t=xxxx）；其它微信键原样保留。
 *
 * <p>**与 urllink 的差异**：本端点**固定传入 expire_time = 当前秒 + 86400**（24 小时后过期），
 * 返回字段是 **openlink** 而非 url_link。入参校验与合并规则完全一致。
 *
 * <p>**副作用**：调用微信 generateScheme（占用微信侧生成配额）。
 */
@Schema(
		name = "WechatFrontWxaUrlSchemaResp",
		description = "小程序 URL Scheme 响应（裸 {data}；data 为微信响应透传，含 openlink）")
public class WechatFrontWxaUrlSchemaRespDoc {

	@Schema(
			description = "微信 generateScheme 响应透传（errcode/errmsg/openlink + 其它微信键）",
			example = "{\"errcode\":0,\"errmsg\":\"ok\",\"openlink\":\"weixin://dl/business/?t=abcd1234\"}")
	public Map<String, Object> data;
}
