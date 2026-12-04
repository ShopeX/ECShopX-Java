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
 * 仅 OpenAPI 文档；小程序模板列表行（恒 5 键）。模板集来自配置 ecshopx.wechat.wxa-template-list-fallback-keys（逗号分隔，缺省 yykweishop）。
 * template_id：key_name LIMIT 1 行（**不过滤禁用**）null→0，无行 0；name=tag trim 优先否则 name（无行空串）；domain 恒五列空数组。
 * authorizer：本公司绑定小程序按 weappTemplate.key_name 匹配 → 12 键行（WechatWxaAuthorizerRowDoc）；无匹配 → {}。
 */
@Schema(name = "WechatWxaTemplateListRow")
public class WechatWxaTemplateListRowDoc {

	@Schema(description = "微信模板ID（无行/null → 0）", example = "12")
	public Integer template_id;

	@Schema(description = "域名结构（恒五列空数组）", example = "{\"requestdomain\":[],\"wsrequestdomain\":[],\"uploaddomain\":[],\"downloaddomain\":[],\"webviewdomain\":[]}")
	public java.util.Map<String, Object> domain;

	@Schema(description = "显示名（tag trim 优先，否则 name；无行空串）", example = "default")
	public String name;

	@Schema(description = "模板 key", example = "yykweishop")
	public String key_name;

	@Schema(description = "授权小程序（12 键行或 {}）", example = "{}")
	public Object authorizer;
}
