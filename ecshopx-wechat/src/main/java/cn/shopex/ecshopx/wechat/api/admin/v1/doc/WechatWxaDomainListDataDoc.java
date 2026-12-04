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
 * 仅 OpenAPI 文档；获取域名 data（恒 2 键 wxDomain/localDomain）。
 * wxDomain：微信 modify_domain(action=get) + setwebviewdomain(action=get) 两次响应合并（**异常静默 → {}**；键随微信返回：requestdomain/wsrequestdomain/uploaddomain/downloaddomain/udpdomain/tcpdomain/webviewdomain/errcode/errmsg 等）。
 * localDomain：模板 domain JSON（无行 → 环境配置 fallback，配置不齐 → {}）+ Redis 五列 token 合并去重。
 */
@Schema(name = "WechatWxaDomainListData")
public class WechatWxaDomainListDataDoc {

	@Schema(description = "微信侧域名配置（两接口响应合并；异常 → {}）", example = "{\"requestdomain\":[\"https://api.example.com\"],\"webviewdomain\":[\"https://m.example.com\"]}")
	public java.util.Map<String, Object> wxDomain;

	@Schema(description = "本地模板域名结构（domain JSON + Redis 合并；五列恒为数组）", example = "{\"requestdomain\":[\"https://api.example.com\"]}")
	public java.util.Map<String, Object> localDomain;
}
