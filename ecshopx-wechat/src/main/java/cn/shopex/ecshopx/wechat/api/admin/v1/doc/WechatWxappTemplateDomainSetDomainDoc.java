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
 * 仅 OpenAPI 文档；设置小程序域名 body.domain 子对象（5 键均 String，可缺席）。
 * requestdomain：必填（null/trim 后空白/字符串0 → 422「request合法域名必填」）；其余 4 键 null → 空串，值 trim。
 * **5 键全部覆盖写 Redis**（缺席键写空串，非增量合并）。
 */
@Schema(name = "WechatWxappTemplateDomainSetDomain")
public class WechatWxappTemplateDomainSetDomainDoc {

	@Schema(description = "request 合法域名（必填；空白/0 → 422「request合法域名必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://api.example.com")
	public String requestdomain;

	@Schema(description = "socket 合法域名（null → 空串覆盖写）", example = "wss://ws.example.com")
	public String wsrequestdomain;

	@Schema(description = "uploadFile 合法域名（null → 空串覆盖写）", example = "https://api.example.com")
	public String uploaddomain;

	@Schema(description = "downloadFile 合法域名（null → 空串覆盖写）", example = "https://cdn.example.com")
	public String downloaddomain;

	@Schema(description = "业务域名（null → 空串覆盖写）", example = "https://m.example.com")
	public String webviewdomain;
}
