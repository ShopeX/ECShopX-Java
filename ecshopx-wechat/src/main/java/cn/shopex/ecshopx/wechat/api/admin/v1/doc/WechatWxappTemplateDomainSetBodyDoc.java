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
 * 仅 OpenAPI 文档；设置小程序域名请求体（**@FlexibleBody(required=false) 类型 DTO WxappTemplateSetDomainRequest**，非 Map）。
 * body/domain 缺席 → domain 5 键全 null → 422「request合法域名必填」。
 * common.system-is-saas=true → 422「当前系统无权限」（SaaS 模式禁写）。
 * 副作用：5 个共享 Redis 键覆盖写（wxappTemplateRequestdomain/Wsrequestdomain/Uploaddomain/Downloaddomain/WebViewdomain）；无 DB 写。
 */
@Schema(name = "WechatWxappTemplateDomainSetBody")
public class WechatWxappTemplateDomainSetBodyDoc {

	@Schema(description = "五列域名对象（缺席 → request合法域名必填 422）", requiredMode = Schema.RequiredMode.REQUIRED)
	public WechatWxappTemplateDomainSetDomainDoc domain;
}
