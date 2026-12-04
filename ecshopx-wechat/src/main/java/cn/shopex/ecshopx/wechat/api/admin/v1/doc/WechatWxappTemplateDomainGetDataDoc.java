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
 * 仅 OpenAPI 文档；获取小程序域名成功 data（恒 5 键，全部 String）。
 * 来源：共享 Redis 键 wxappTemplateRequestdomain/Wsrequestdomain/Uploaddomain/Downloaddomain/WebViewdomain（全局模板域名，非按模板 key）；缺失 → 空串，值 trim。
 */
@Schema(name = "WechatWxappTemplateDomainGetData")
public class WechatWxappTemplateDomainGetDataDoc {

	@Schema(description = "request 合法域名（Redis 缺失 → 空串；trim）", example = "https://api.example.com")
	public String requestdomain;

	@Schema(description = "socket 合法域名（Redis 缺失 → 空串；trim）", example = "wss://ws.example.com")
	public String wsrequestdomain;

	@Schema(description = "uploadFile 合法域名（Redis 缺失 → 空串；trim）", example = "https://api.example.com")
	public String uploaddomain;

	@Schema(description = "downloadFile 合法域名（Redis 缺失 → 空串；trim）", example = "https://cdn.example.com")
	public String downloaddomain;

	@Schema(description = "业务域名（Redis 缺失 → 空串；trim）", example = "https://m.example.com")
	public String webviewdomain;
}
