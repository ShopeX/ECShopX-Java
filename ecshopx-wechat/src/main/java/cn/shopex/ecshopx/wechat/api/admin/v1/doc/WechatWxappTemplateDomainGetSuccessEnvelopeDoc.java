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
 * 仅 OpenAPI 文档；获取小程序域名成功信封（标准 ApiResult）。只读 Redis，无写副作用；GET 不触发类级 @ShopLog。
 * @Activated(routeAlias="wechat.wxappTemplate.domain"，与 PUT /domain 共用)；类级 DINGO/DINGO_422；produces=application/json。
 */
@Schema(name = "WechatWxappTemplateDomainGetSuccessEnvelope")
public class WechatWxappTemplateDomainGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "五列域名（恒 5 键 String）")
	public WechatWxappTemplateDomainGetDataDoc data;
}
