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
 * 仅 OpenAPI 文档；保存域名 token 服务「未绑定或已解绑」失败信封（HTTP 仍 200，data 含 code=400001、status_code=400）。
 */
@Schema(name = "WechatWxaSaveDomainUnboundAuthFailEnvelope")
public class WechatWxaSaveDomainUnboundAuthFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatWxaSaveDomainUnboundAuthFailDataDoc data;
}
